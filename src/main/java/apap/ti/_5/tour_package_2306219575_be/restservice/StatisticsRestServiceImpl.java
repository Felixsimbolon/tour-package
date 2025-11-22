package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.model.OrderedQuantity;
import apap.ti._5.tour_package_2306219575_be.repository.OrderedQuantityDb;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.MonthlyRevenueResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.RevenueByActivityTypeResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.StatisticsResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.YearlyRevenueResponseDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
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
        // Year is required
        if (year == null) {
            throw new IllegalArgumentException("Year parameter is required");
        }
        
        // Get all fulfilled OrderedQuantity
        List<OrderedQuantity> fulfilledOrderedQuantities = orderedQuantityDb.findAll().stream()
                .filter(oq -> !oq.getDeleted())
                .filter(oq -> oq.getPlan() != null && "Fulfilled".equals(oq.getPlan().getStatus()))
                .collect(Collectors.toList());
        
        // If month is provided, return detail for that month with breakdown per activityType
        if (month != null) {
            Map<String, Long> revenueByType = new HashMap<>();
            Long totalRevenue = 0L;
            
            for (OrderedQuantity oq : fulfilledOrderedQuantities) {
                if (isOrderedQuantityRelevant(oq, year, month)) {
                    String activityType = oq.getActivity().getActivityType();
                    Long revenue = oq.getPrice() * oq.getOrderedQuota();
                    
                    revenueByType.merge(activityType, revenue, Long::sum);
                    totalRevenue += revenue;
                }
            }
            
            // Ensure all activity types are present (set 0 if no revenue)
            revenueByType.putIfAbsent("Flight", 0L);
            revenueByType.putIfAbsent("Accommodation", 0L);
            revenueByType.putIfAbsent("Vehicle Rental", 0L);
            
            // Convert to list of DTO
            List<RevenueByActivityTypeResponseDTO> revenueList = revenueByType.entrySet().stream()
                    .map(entry -> RevenueByActivityTypeResponseDTO.builder()
                            .activityType(entry.getKey())
                            .totalRevenue(entry.getValue())
                            .build())
                    .sorted((a, b) -> b.getTotalRevenue().compareTo(a.getTotalRevenue()))
                    .collect(Collectors.toList());
            
            return StatisticsResponseDTO.builder()
                    .year(year)
                    .month(month)
                    .revenueByActivityType(revenueList)
                    .totalRevenue(totalRevenue)
                    .build();
        }
        
        // If month is NOT provided, return revenue by activity type for the entire year
        Map<String, Long> revenueByType = new HashMap<>();
        Long totalYearRevenue = 0L;
        
        // Calculate revenue for each activity type in the year
        for (OrderedQuantity oq : fulfilledOrderedQuantities) {
            if (isOrderedQuantityRelevant(oq, year, null)) {
                String activityType = oq.getActivity().getActivityType();
                Long revenue = oq.getPrice() * oq.getOrderedQuota();
                
                revenueByType.merge(activityType, revenue, Long::sum);
                totalYearRevenue += revenue;
            }
        }
        
        // Ensure all activity types are present (set 0 if no revenue)
        revenueByType.putIfAbsent("Flight", 0L);
        revenueByType.putIfAbsent("Accommodation", 0L);
        revenueByType.putIfAbsent("Vehicle Rental", 0L);
        
        // Convert to list of DTO
        List<RevenueByActivityTypeResponseDTO> revenueList = revenueByType.entrySet().stream()
                .map(entry -> RevenueByActivityTypeResponseDTO.builder()
                        .activityType(entry.getKey())
                        .totalRevenue(entry.getValue())
                        .build())
                .sorted((a, b) -> b.getTotalRevenue().compareTo(a.getTotalRevenue()))
                .collect(Collectors.toList());
        
        return StatisticsResponseDTO.builder()
                .year(year)
                .month(null)
                .revenueByActivityType(revenueList)
                .totalRevenue(totalYearRevenue)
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

    @Override
    public List<YearlyRevenueResponseDTO> getYearlyRevenue(Integer year) {
        // Get all fulfilled OrderedQuantity
        List<OrderedQuantity> fulfilledOrderedQuantities = orderedQuantityDb.findAll().stream()
                .filter(oq -> !oq.getDeleted())
                .filter(oq -> oq.getPlan() != null && "Fulfilled".equals(oq.getPlan().getStatus()))
                .collect(Collectors.toList());

        // Initialize revenue for all 12 months
        List<YearlyRevenueResponseDTO> monthlyData = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            monthlyData.add(YearlyRevenueResponseDTO.builder()
                    .month(month)
                    .year(year)
                    .totalRevenue(0L)
                    .build());
        }

        // Calculate revenue for each month
        for (OrderedQuantity oq : fulfilledOrderedQuantities) {
            if (isOrderedQuantityRelevant(oq, year, null)) {
                LocalDateTime oqStart = oq.getStartDate();
                LocalDateTime oqEnd = oq.getEndDate();
                Long revenue = oq.getPrice() * oq.getOrderedQuota();

                // Add revenue to all months that overlap with the OrderedQuantity duration
                for (int month = 1; month <= 12; month++) {
                    YearMonth filterYearMonth = YearMonth.of(year, month);
                    YearMonth startYearMonth = YearMonth.of(oqStart.getYear(), oqStart.getMonthValue());
                    YearMonth endYearMonth = YearMonth.of(oqEnd.getYear(), oqEnd.getMonthValue());

                    if (!startYearMonth.isAfter(filterYearMonth) && !endYearMonth.isBefore(filterYearMonth)) {
                        YearlyRevenueResponseDTO monthData = monthlyData.get(month - 1);
                        monthData.setTotalRevenue(monthData.getTotalRevenue() + revenue);
                    }
                }
            }
        }

        return monthlyData;
    }

    @Override
    public MonthlyRevenueResponseDTO getMonthlyRevenue(Integer year, Integer month) {
        // Get all fulfilled OrderedQuantity
        List<OrderedQuantity> fulfilledOrderedQuantities = orderedQuantityDb.findAll().stream()
                .filter(oq -> !oq.getDeleted())
                .filter(oq -> oq.getPlan() != null && "Fulfilled".equals(oq.getPlan().getStatus()))
                .collect(Collectors.toList());

        // Calculate revenue breakdown by activityType
        Map<String, Long> revenueByType = new HashMap<>();
        Long totalRevenue = 0L;

        for (OrderedQuantity oq : fulfilledOrderedQuantities) {
            if (isOrderedQuantityRelevant(oq, year, month)) {
                String activityType = oq.getActivity().getActivityType();
                Long revenue = oq.getPrice() * oq.getOrderedQuota();
                
                revenueByType.merge(activityType, revenue, Long::sum);
                totalRevenue += revenue;
            }
        }
        
        // Ensure all activity types are present (set 0 if no revenue)
        revenueByType.putIfAbsent("Flight", 0L);
        revenueByType.putIfAbsent("Accommodation", 0L);
        revenueByType.putIfAbsent("Vehicle Rental", 0L);

        // Convert to list of DTO
        List<RevenueByActivityTypeResponseDTO> revenueList = revenueByType.entrySet().stream()
                .map(entry -> RevenueByActivityTypeResponseDTO.builder()
                        .activityType(entry.getKey())
                        .totalRevenue(entry.getValue())
                        .build())
                .sorted((a, b) -> b.getTotalRevenue().compareTo(a.getTotalRevenue()))
                .collect(Collectors.toList());

        return MonthlyRevenueResponseDTO.builder()
                .year(year)
                .month(month)
                .totalRevenue(totalRevenue)
                .revenueByActivityType(revenueList)
                .build();
    }
}