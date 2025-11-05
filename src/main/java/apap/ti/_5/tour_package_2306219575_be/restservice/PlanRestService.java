package apap.ti._5.tour_package_2306219575_be.restservice;

import java.util.List;

import apap.ti._5.tour_package_2306219575_be.model.Plan;
import apap.ti._5.tour_package_2306219575_be.restdto.request.plan.CreatePlanRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.CreatePlanResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.PlanListResponseDTO;

public interface PlanRestService {
    CreatePlanResponseDTO createPlan(String packageId, CreatePlanRequestDTO requestDTO);
    List<PlanListResponseDTO> getPlansByPackageId(String packageId);
}