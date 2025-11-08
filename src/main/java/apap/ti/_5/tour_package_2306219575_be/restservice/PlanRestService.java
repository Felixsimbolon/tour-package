package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.restdto.request.plan.CreatePlanRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.plan.UpdatePlanRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.CreatePlanResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.PlanDetailResponseDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.plan.PlanListResponseDTO;

import java.util.List;
import java.util.UUID;

public interface PlanRestService {
    CreatePlanResponseDTO createPlan(String packageId, CreatePlanRequestDTO requestDTO);
    List<PlanListResponseDTO> getPlansByPackageId(String packageId);
    PlanDetailResponseDTO getPlanById(UUID planId);
    PlanDetailResponseDTO getPlanForEdit(UUID planId);
    PlanDetailResponseDTO updatePlan(UUID planId, UpdatePlanRequestDTO requestDTO);
    PlanDetailResponseDTO deletePlan(UUID planId);
    CreatePlanResponseDTO getCreatePlanForm(String packageId);

}