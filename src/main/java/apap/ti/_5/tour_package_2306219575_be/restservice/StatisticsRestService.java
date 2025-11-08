package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.restdto.response.statistics.StatisticsResponseDTO;

public interface StatisticsRestService {
    StatisticsResponseDTO getPotentialRevenue(Integer year, Integer month);
}