package org.example.bugExample.connectionPool;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;


@Service
public class ConnectionPoolDemoService {
    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public ConnectionPoolDemoService(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }
    /** 场景 1：绕过框架手动借连接，忘了 close()。 */
    public void leak() throws SQLException {
        Connection c = dataSource.getConnection();
        Statement s = c.createStatement();
        s.execute("SELECT 1");
    }
    /** 场景 2：慢 SQL，执行 20 秒，期间占着连接。 */
    public void slowSql(){
        jdbcTemplate.queryForObject("SELECT SLEEP(20)",Integer.class);
    }
    /** 场景 3：事务里调用慢接口。SQL 很快，但事务没结束，连接就一直不还。 */
    @Transactional
    public void slowTransaction(){
        jdbcTemplate.queryForObject("SELECT 1",Integer.class);
        callLargeModel();
    }
    /** 正常查询。 */
    public void query(){
        jdbcTemplate.queryForObject("SELECT 1",Integer.class);
    }

    /** 模拟调用大模型接口，耗时 20 秒。 */
    private void callLargeModel(){
        try {
            Thread.sleep(20_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
