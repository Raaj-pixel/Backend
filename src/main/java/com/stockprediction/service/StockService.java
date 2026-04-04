package com.stockprediction.service;

import com.stockprediction.model.Stock;
import com.stockprediction.repository.StockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.stockprediction.model.StockRecord;
import java.util.List;
import java.util.Optional;

@Service
public class StockService {

    private static final Logger logger = LoggerFactory.getLogger(StockService.class);

    @Autowired
    private StockRepository stockRepository;

    public List<Stock> getAllStocks() {
        return stockRepository.findAll();
    }

    public Optional<Stock> getStockHistory(String stockName) {
        return stockRepository.findByName(stockName);
    }

    @Transactional
    public Stock saveRecord(String stockName, StockRecord record) {
        Optional<Stock> stockOpt = stockRepository.findByName(stockName);
        if (stockOpt.isEmpty()) {
            throw new RuntimeException("Stock not found: " + stockName);
        }
        Stock stock = stockOpt.get();
        record.setStock(stock);
        stock.getRecords().add(record);
        stockRepository.save(stock);
        
        logger.info("Successfully added new stock record for stock: {} on date: {}", stock.getName(), record.getDate());
        return stock;
    }
}
