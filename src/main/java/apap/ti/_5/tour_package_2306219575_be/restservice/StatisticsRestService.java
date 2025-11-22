package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.StatisticsResponseDTO;

import java.util.List;
import java.util.Map;

public interface StatisticsRestService {
    StatisticsResponseDTO getPotentialRevenue(Integer year, Integer month);
    List<Map<String, Object>> getYearlyRevenue(Integer year);
    Map<String, Object> getMonthlyRevenue(Integer year, Integer month);
}