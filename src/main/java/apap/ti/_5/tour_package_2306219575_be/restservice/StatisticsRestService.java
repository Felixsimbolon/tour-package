package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.MonthlyRevenueResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.StatisticsResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.YearlyRevenueResponseDTO;

import java.util.List;

public interface StatisticsRestService {
    StatisticsResponseDTO getPotentialRevenue(Integer year, Integer month);
    List<YearlyRevenueResponseDTO> getYearlyRevenue(Integer year);
    MonthlyRevenueResponseDTO getMonthlyRevenue(Integer year, Integer month);
}