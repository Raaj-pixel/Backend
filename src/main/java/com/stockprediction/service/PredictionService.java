package com.stockprediction.service;

import com.stockprediction.model.Prediction;
import com.stockprediction.model.StockRecord;
import com.stockprediction.model.Stock;
import com.stockprediction.repository.StockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class PredictionService {

    private static final Logger logger = LoggerFactory.getLogger(PredictionService.class);

    @Autowired
    private StockRepository stockRepository;

    @Transactional
    public Prediction predictNextPrice(String stockName) {
        Optional<Stock> stockOpt = stockRepository.findByName(stockName);
        if (stockOpt.isEmpty()) {
            throw new RuntimeException("Stock not found");
        }
        
        Stock stock = stockOpt.get();
        List<StockRecord> records = stock.getRecords();
        if (records == null || records.isEmpty()) {
            throw new RuntimeException("No historical records");
        }

        records.sort(Comparator.comparing(StockRecord::getDate));

        int size = records.size();
        int days = Math.min(5, size);
        double sum = 0.0;
        
        for (int i = size - days; i < size; i++) {
            sum += records.get(i).getClosePrice();
        }
        
        double avg = sum / days;
        
        LocalDate lastDate = records.get(size - 1).getDate();
        
        Prediction prediction = new Prediction();
        prediction.setPredictedPrice(avg);
        prediction.setPredictedDate(lastDate.plusDays(1));
        
        // Critical Fix: Map the owner side of the bidirectional association
        prediction.setStock(stock);
        
        stock.getPredictions().add(prediction);
        stockRepository.save(stock);
        
        logger.info("Successfully saved new prediction for stock: {} at predicted price: {}", stock.getName(), prediction.getPredictedPrice());
        
        List<Prediction> preds = stock.getPredictions();
        return preds.get(preds.size() - 1);
    }

    public List<Prediction> getPredictions(String stockName) {
        return stockRepository.findByName(stockName)
                .map(Stock::getPredictions)
                .orElse(List.of());
    }
}
