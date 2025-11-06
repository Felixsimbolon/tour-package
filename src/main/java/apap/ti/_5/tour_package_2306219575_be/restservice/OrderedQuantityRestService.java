package apap.ti._5.tour_package_2306219575_be.restservice;

import apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity.CreateOrderedQuantityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.request.orderedactivity.UpdateOrderedQuantityRequestDTO;
import apap.ti._5.tour_package_2306219575_be.restdto.response.orderedquantity.OrderedQuantityResponseDTO;

import java.util.UUID;

public interface OrderedQuantityRestService {
    OrderedQuantityResponseDTO addOrderedQuantityToPlan(UUID planId, CreateOrderedQuantityRequestDTO requestDTO);
    OrderedQuantityResponseDTO updateOrderedQuantity(UUID orderedQuantityId, UpdateOrderedQuantityRequestDTO requestDTO);
    void deleteOrderedQuantity(UUID orderedQuantityId);
}