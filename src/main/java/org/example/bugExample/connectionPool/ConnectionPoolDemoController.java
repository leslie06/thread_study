package org.example.bugExample.connectionPool;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.SQLException;

/**
 * 测试：
 场景一：慢 SQL（/slow）

 for i in 1 2 3; do curl -s http://127.0.0.1:8080/slow & done
 sleep 1
 curl http://127.0.0.1:8080/pool; echo
 curl http://127.0.0.1:8080/query; echo
 wait

 场景二：长事务（/tx）
 场景一全部返回后直接执行，不用重启：

 for i in 1 2 3; do curl -s http://127.0.0.1:8080/tx & done
 sleep 1
 curl http://127.0.0.1:8080/pool; echo
 curl http://127.0.0.1:8080/query; echo
 wait

 场景三：连接泄漏（/leak）

 for i in 1 2 3; do curl -s http://127.0.0.1:8080/leak; echo; done
 curl http://127.0.0.1:8080/pool; echo
 curl http://127.0.0.1:8080/query; echo

 */

@RestController
public class ConnectionPoolDemoController {
    private final ConnectionPoolDemoService service;
    private final DataSource dataSource;

    public ConnectionPoolDemoController(ConnectionPoolDemoService service, DataSource dataSource) {
        this.service = service;
        this.dataSource = dataSource;
    }

    @GetMapping("/leak")
    public String leak() throws SQLException {
        service.leak();
        return "查询完成，但没有归还连接\n";
    }

    @GetMapping("/slow")
    public String slow() {
        service.slowSql();
        return "慢 SQL 执行完\n";
    }

    @GetMapping("/tx")
    public String tx() {
        service.slowTransaction();
        return "长事务执行完\n";
    }

    /** 正常查库的接口，是“受害者”。 */
    @GetMapping("/query")
    public String query() {
        long start = System.currentTimeMillis();
        try {
            service.query();
            return "成功，耗时 " + (System.currentTimeMillis() - start) + "ms\n";
        } catch (Exception e) {
            return "失败，耗时 " + (System.currentTimeMillis() - start) + "ms：" + e.getMessage() + "\n";
        }
    }

    /** 不查库的接口，用来观察它会不会也被拖死。 */
    @GetMapping("/hello")
    public String hello() {
        return "hello\n";
    }

    /** 查看连接池状态。 */
    @GetMapping("/pool")
    public String pool() {
        HikariPoolMXBean pool = ((HikariDataSource) dataSource).getHikariPoolMXBean();
        if (pool == null) {
            return "连接池还没初始化，先访问一次 /query\n";
        }
        return String.format("使用中=%d 空闲=%d 排队等待=%d%n",
                pool.getActiveConnections(), pool.getIdleConnections(), pool.getThreadsAwaitingConnection());
    }
}
