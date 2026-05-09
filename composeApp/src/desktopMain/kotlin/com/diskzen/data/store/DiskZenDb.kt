package com.diskzen.data.store

import com.diskzen.domain.model.FileItem
import com.diskzen.ui.theme.FileKind
import java.io.File
import java.nio.file.Paths
import java.sql.Connection
import java.sql.DriverManager

/**
 * DiskZen 进程级 SQLite 持久化层 — 缓存目录扫描结果 (一级子项 + 文件夹递归 size).
 *
 * 文件: ~/Library/Application Support/DiskZen/cache.db
 *
 * 表 dir_child: 复合主键 (parent_path, child_path).
 * 单 connection 复用; SQLite JDBC 自身 synchronized at C 层, 这里不再加锁.
 *
 * 用途: 关掉 App 再开,DirCache memory cold 时从 DB 读回, 不必重扫.
 *
 * 注意: 写入是 [com.diskzen.domain.scan.DirCache] 那侧 fire-and-forget 通过
 *       limitedParallelism(1) 串行化的; 这里 API 都是同步 JDBC 调用, 在 IO dispatcher
 *       内执行才不阻塞 UI.
 */
object DiskZenDb {
    private const val DB_RELATIVE = "Library/Application Support/DiskZen/cache.db"

    @Volatile
    private var conn: Connection? = null

    /** Application 启动时调用一次. 幂等. */
    fun init() {
        if (conn != null) return
        // sqlite-jdbc 在某些 fat-jar 打包下需要显式 Class.forName 触发驱动注册.
        runCatching { Class.forName("org.sqlite.JDBC") }
        val home = System.getProperty("user.home") ?: "."
        val dbFile = File(home, DB_RELATIVE)
        dbFile.parentFile?.mkdirs()
        val url = "jdbc:sqlite:${dbFile.absolutePath}"
        val c = DriverManager.getConnection(url)
        c.autoCommit = true
        // WAL 让读不阻塞写; synchronous=NORMAL 因为丢一点点 cache 不致命.
        c.createStatement().use { stmt ->
            stmt.executeUpdate("PRAGMA journal_mode = WAL")
            stmt.executeUpdate("PRAGMA synchronous = NORMAL")
            stmt.executeUpdate("PRAGMA temp_store = MEMORY")
            stmt.executeUpdate(
                """
                CREATE TABLE IF NOT EXISTS dir_child (
                    parent_path  TEXT    NOT NULL,
                    child_path   TEXT    NOT NULL,
                    name         TEXT    NOT NULL,
                    size         INTEGER NOT NULL,
                    is_dir       INTEGER NOT NULL,
                    size_pending INTEGER NOT NULL,
                    kind         TEXT    NOT NULL,
                    modified_ms  INTEGER NOT NULL,
                    PRIMARY KEY (parent_path, child_path)
                )
                """.trimIndent(),
            )
            stmt.executeUpdate(
                "CREATE INDEX IF NOT EXISTS idx_dir_child_parent ON dir_child(parent_path)",
            )
        }
        conn = c
        // 进程退出时 flush WAL → 主 db 文件
        Runtime.getRuntime().addShutdownHook(
            Thread {
                runCatching { close() }
            },
        )
    }

    fun getByParent(parentPath: String): List<FileItem> {
        val c = conn ?: return emptyList()
        val sql =
            "SELECT child_path, name, size, is_dir, size_pending, kind, modified_ms " +
                "FROM dir_child WHERE parent_path = ?"
        return c.prepareStatement(sql).use { ps ->
            ps.setString(1, parentPath)
            ps.executeQuery().use { rs ->
                buildList {
                    while (rs.next()) {
                        val isDir = rs.getInt(4) != 0
                        val pending = rs.getInt(5) != 0
                        val kindStr = rs.getString(6)
                        add(
                            FileItem(
                                path = Paths.get(rs.getString(1)),
                                name = rs.getString(2),
                                size = rs.getLong(3),
                                isDir = isDir,
                                sizePending = pending,
                                kind = runCatching { FileKind.valueOf(kindStr) }.getOrDefault(FileKind.Doc),
                                modifiedMs = rs.getLong(7),
                            ),
                        )
                    }
                }
            }
        }
    }

    /** 整体替换 [parentPath] 下的子项. 原子事务. */
    fun replaceByParent(parentPath: String, items: List<FileItem>) {
        val c = conn ?: return
        val wasAuto = c.autoCommit
        c.autoCommit = false
        try {
            c.prepareStatement("DELETE FROM dir_child WHERE parent_path = ?").use { ps ->
                ps.setString(1, parentPath)
                ps.executeUpdate()
            }
            if (items.isNotEmpty()) {
                c.prepareStatement(
                    "INSERT INTO dir_child " +
                        "(parent_path, child_path, name, size, is_dir, size_pending, kind, modified_ms) " +
                        "VALUES (?,?,?,?,?,?,?,?)",
                ).use { ps ->
                    for (it in items) {
                        ps.setString(1, parentPath)
                        ps.setString(2, it.path.toString())
                        ps.setString(3, it.name)
                        ps.setLong(4, it.size)
                        ps.setInt(5, if (it.isDir) 1 else 0)
                        ps.setInt(6, if (it.sizePending) 1 else 0)
                        ps.setString(7, it.kind.name)
                        ps.setLong(8, it.modifiedMs)
                        ps.addBatch()
                    }
                    ps.executeBatch()
                }
            }
            c.commit()
        } catch (e: Throwable) {
            runCatching { c.rollback() }
            throw e
        } finally {
            c.autoCommit = wasAuto
        }
    }

    fun finalizeChildSize(parentPath: String, childPath: String, newSize: Long) {
        val c = conn ?: return
        val sql =
            "UPDATE dir_child SET size = ?, size_pending = 0 " +
                "WHERE parent_path = ? AND child_path = ?"
        c.prepareStatement(sql).use { ps ->
            ps.setLong(1, newSize)
            ps.setString(2, parentPath)
            ps.setString(3, childPath)
            ps.executeUpdate()
        }
    }

    /**
     * 失效目标 + 所有后代 entry.
     *
     * 用 ESCAPE '!' 让 LIKE 中的 _ 和 % 字面量正确转义 (路径里出现这些字符虽少但合法).
     */
    fun deleteRecursive(path: String) {
        val c = conn ?: return
        val escaped = path
            .replace("!", "!!")
            .replace("_", "!_")
            .replace("%", "!%")
        val sep = File.separator
        val sql =
            "DELETE FROM dir_child WHERE parent_path = ? OR parent_path LIKE ? ESCAPE '!'"
        c.prepareStatement(sql).use { ps ->
            ps.setString(1, path)
            ps.setString(2, escaped + sep + "%")
            ps.executeUpdate()
        }
    }

    fun close() {
        conn?.close()
        conn = null
    }
}
