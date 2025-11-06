package org.redisson.monitor.service;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.WriteApi;
import com.influxdb.client.domain.WritePrecision;
import org.redisson.monitor.model.LockStats;
import org.redisson.monitor.model.TransactionStats;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatsStorageService {

    @Autowired
    private InfluxDBClient influxDBClient;

    /**
     * 保存锁统计数据到InfluxDB
     */
    public void saveLockStats(List<LockStats> lockStatsList) {
        try (WriteApi writeApi = influxDBClient.getWriteApi()) {
            for (LockStats stats : lockStatsList) {
                writeApi.writeMeasurement(WritePrecision.NS, stats);
            }
        } catch (Exception e) {
            // 处理异常
            e.printStackTrace();
        }
    }

    /**
     * 保存事务统计数据到InfluxDB
     */
    public void saveTransactionStats(List<TransactionStats> transactionStatsList) {
        try (WriteApi writeApi = influxDBClient.getWriteApi()) {
            for (TransactionStats stats : transactionStatsList) {
                writeApi.writeMeasurement(WritePrecision.NS, stats);
            }
        } catch (Exception e) {
            // 处理异常
            e.printStackTrace();
        }
    }
}
