package com.rishaad.staybooking.staysphere.service;

import com.rishaad.staybooking.staysphere.dto.HotelPriceResponseDto;
import com.rishaad.staybooking.staysphere.dto.HotelSearchRequestDto;
import com.rishaad.staybooking.staysphere.dto.InventoryDto;
import com.rishaad.staybooking.staysphere.dto.UpdateInventoryRequestDto;
import com.rishaad.staybooking.staysphere.entity.Room;
import org.springframework.data.domain.Page;
import java.util.List;

/**
 * Service interface defining inventory-related business operations.
 */
public interface InventoryService {

    /**
     * Initializes inventory records for a room for one year.
     *
     * @param room room for which inventory is initialized
     */
    void initializeRoomForAYear(Room room);

    /**
     * Deletes all inventory records associated with a room.
     *
     * @param room room whose inventory records are deleted
     */
    void deleteAllInventories(Room room);

    /**
     * Searches hotels based on inventory availability and search criteria.
     *
     * @param hotelSearchRequestDto hotel search criteria
     * @return paginated hotel price details
     */
    Page<HotelPriceResponseDto> searchHotels(HotelSearchRequestDto hotelSearchRequestDto);

    /**
     * Updates future inventory prices for the specified room.
     *
     * @param room room whose future inventory prices should be updated
     */
    void updateRoomPrice(Room room);

    /**
     * Retrieves all inventory records for the specified room.
     *
     * @param roomId unique identifier of the room
     * @return list of inventory records ordered by date
     */
    List<InventoryDto> getAllInventoryByRoom(Long roomId);

    /**
     * Updates inventory settings for the specified room.
     *
     * @param roomId unique identifier of the room
     * @param updateInventoryRequestDto inventory update request
     */
    void updateInventory(Long roomId, UpdateInventoryRequestDto updateInventoryRequestDto);
}
