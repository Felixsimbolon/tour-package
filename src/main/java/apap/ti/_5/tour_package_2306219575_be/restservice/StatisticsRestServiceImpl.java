package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.OrderedQuantity;
import apap.ti._5.tour_package_2306219575_be.repository.OrderedQuantityDb;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.RevenueByActivityTypeResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.StatisticsResponseDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatisticsRestServiceImpl implements StatisticsRestService {

    private final OrderedQuantityDb orderedQuantityDb;

    public StatisticsRestServiceImpl(OrderedQuantityDb orderedQuantityDb) {
        this.orderedQuantityDb = orderedQuantityDb;
    }

    @Override
    public StatisticsResponseDTO getPotentialRevenue(Integer year, Integer month) {
        // 1. Get all OrderedQuantity yang tidak deleted
        List<OrderedQuantity> allOrderedQuantities = orderedQuantityDb.findAll().stream()
                .filter(oq -> !oq.getDeleted())
                .collect(Collectors.toList());

        // 2. Filter dan hitung revenue berdasarkan duration
        Map<String, Long> revenueByType = new HashMap<>();
        
        for (OrderedQuantity oq : allOrderedQuantities) {
            // Cek apakah OrderedQuantity ini relevan untuk filter year/month yang dipilih
            if (isOrderedQuantityRelevant(oq, year, month)) {
                String activityType = oq.getActivity().getActivityType();
                Long revenue = oq.getPrice() * oq.getOrderedQuota();
                
                revenueByType.merge(activityType, revenue, Long::sum);
            }
        }

        // 3. Convert map to list of DTO
        List<RevenueByActivityTypeResponseDTO> revenueList = revenueByType.entrySet().stream()
                .map(entry -> RevenueByActivityTypeResponseDTO.builder()
                        .activityType(entry.getKey())
                        .totalRevenue(entry.getValue())
                        .build())
                .sorted((a, b) -> b.getTotalRevenue().compareTo(a.getTotalRevenue())) // Sort descending
                .collect(Collectors.toList());

        // 4. Calculate total revenue
        Long totalRevenue = revenueList.stream()
                .mapToLong(RevenueByActivityTypeResponseDTO::getTotalRevenue)
                .sum();

        // 5. Build response
        return StatisticsResponseDTO.builder()
                .year(year)
                .month(month)
                .revenueByActivityType(revenueList)
                .totalRevenue(totalRevenue)
                .build();
    }

    /**
     * Cek apakah OrderedQuantity relevan untuk filter year/month yang dipilih
     * OrderedQuantity dianggap relevan jika duration-nya overlap dengan bulan/tahun yang dipilih
     */
    private boolean isOrderedQuantityRelevant(OrderedQuantity oq, Integer year, Integer month) {
        LocalDateTime oqStart = oq.getStartDate();
        LocalDateTime oqEnd = oq.getEndDate();

        // Jika tidak ada filter, semua OrderedQuantity relevan
        if (year == null && month == null) {
            return true;
        }

        // Filter berdasarkan year saja
        if (year != null && month == null) {
            int startYear = oqStart.getYear();
            int endYear = oqEnd.getYear();
            
            // OrderedQuantity relevan jika tahunnya overlap dengan year yang dipilih
            return startYear <= year && endYear >= year;
        }

        // Filter berdasarkan year dan month
        if (year != null && month != null) {
            // Buat YearMonth untuk start, end, dan filter
            YearMonth filterYearMonth = YearMonth.of(year, month);
            YearMonth startYearMonth = YearMonth.of(oqStart.getYear(), oqStart.getMonthValue());
            YearMonth endYearMonth = YearMonth.of(oqEnd.getYear(), oqEnd.getMonthValue());
            
            // OrderedQuantity relevan jika bulannya overlap dengan filter
            return !startYearMonth.isAfter(filterYearMonth) && !endYearMonth.isBefore(filterYearMonth);
        }

        return false;
    }
}