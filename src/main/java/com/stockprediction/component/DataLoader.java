package com.stockprediction.component;

import com.stockprediction.model.Stock;
import com.stockprediction.model.StockRecord;
import com.stockprediction.repository.StockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

    @Autowired
    private StockRepository stockRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (stockRepository.count() == 0) {
            logger.info("Database is empty. Populating sample stock data to NeonDB...");
            
            // TCS Data
            Stock tcs = new Stock();
            tcs.setName("TCS");
            addRecord(tcs, "2026-03-20", 3520.0, 3500.0, 3550.0, 3490.0, 150000L);
            addRecord(tcs, "2026-03-21", 3545.0, 3520.0, 3560.0, 3510.0, 160000L);
            addRecord(tcs, "2026-03-22", 3560.0, 3545.0, 3580.0, 3530.0, 170000L);
            addRecord(tcs, "2026-03-23", 3550.0, 3560.0, 3570.0, 3520.0, 145000L);
            addRecord(tcs, "2026-03-24", 3575.0, 3550.0, 3600.0, 3540.0, 180000L);
            stockRepository.save(tcs);
            logger.info("Successfully inserted stock data for TCS.");

            // Infosys Data
            Stock infosys = new Stock();
            infosys.setName("Infosys");
            addRecord(infosys, "2026-03-20", 1490.0, 1480.0, 1500.0, 1470.0, 120000L);
            addRecord(infosys, "2026-03-21", 1505.0, 1490.0, 1515.0, 1485.0, 130000L);
            addRecord(infosys, "2026-03-22", 1510.0, 1505.0, 1520.0, 1495.0, 125000L);
            addRecord(infosys, "2026-03-23", 1525.0, 1510.0, 1535.0, 1500.0, 140000L);
            addRecord(infosys, "2026-03-24", 1530.0, 1525.0, 1540.0, 1515.0, 135000L);
            stockRepository.save(infosys);
            logger.info("Successfully inserted stock data for Infosys.");

            // Reliance Data
            Stock reliance = new Stock();
            reliance.setName("Reliance");
            addRecord(reliance, "2026-03-20", 2870.0, 2850.0, 2880.0, 2840.0, 200000L);
            addRecord(reliance, "2026-03-21", 2890.0, 2870.0, 2900.0, 2860.0, 210000L);
            addRecord(reliance, "2026-03-22", 2905.0, 2890.0, 2915.0, 2880.0, 195000L);
            addRecord(reliance, "2026-03-23", 2910.0, 2905.0, 2925.0, 2890.0, 205000L);
            addRecord(reliance, "2026-03-24", 2930.0, 2910.0, 2940.0, 2900.0, 220000L);
            stockRepository.save(reliance);
            logger.info("Successfully inserted stock data for Reliance.");
        } else {
            logger.info("Database already contains stock data. Existing sample stock data remains untouched.");
        }
    }

    private void addRecord(Stock stock, String date, double close, double open, double high, double low, long volume) {
        StockRecord record = new StockRecord();
        record.setDate(LocalDate.parse(date));
        record.setClosePrice(close);
        record.setOpenPrice(open);
        record.setHighPrice(high);
        record.setLowPrice(low);
        record.setVolume(volume);
        record.setStock(stock);
        stock.getRecords().add(record);
    }
}
