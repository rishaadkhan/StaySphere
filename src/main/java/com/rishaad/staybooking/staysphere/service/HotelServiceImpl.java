package com.rishaad.staybooking.staysphere.service;

import com.rishaad.staybooking.staysphere.dto.HotelDto;
import com.rishaad.staybooking.staysphere.dto.HotelInfoDto;
import com.rishaad.staybooking.staysphere.dto.RoomDto;
import com.rishaad.staybooking.staysphere.entity.Hotel;
import com.rishaad.staybooking.staysphere.entity.Room;
import com.rishaad.staybooking.staysphere.entity.User;
import com.rishaad.staybooking.staysphere.exception.ResourceNotFoundException;
import com.rishaad.staybooking.staysphere.exception.UnAuthorisedException;
import com.rishaad.staybooking.staysphere.repository.HotelRepository;
import com.rishaad.staybooking.staysphere.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import static com.rishaad.staybooking.staysphere.util.AppUtils.getCurrentUser;

@Service
@Slf4j
@RequiredArgsConstructor
/*
 * Service implementation handling hotel-related business operations.
 */
public class HotelServiceImpl implements HotelService {

    /** Repository for hotel persistence operations. */
    private final HotelRepository hotelRepository;
    /** Mapper used for converting between entities and DTOs. */
    private final ModelMapper modelMapper;
    /** Service responsible for hotel inventory operations. */
    private final InventoryService inventoryService;
    /** Repository for room persistence operations. */
    private final RoomRepository roomRepository;

    @Override
    public HotelDto createNewHotel(HotelDto hotelDto) {
        log.info("Creating a new hotel with name : {}", hotelDto.getName());
        Hotel hotel = modelMapper.map(hotelDto, Hotel.class);
        User user = getCurrentUser();
        hotel.setOwner(user);
        hotel = hotelRepository.save(hotel);
        log.info("Created a new hotel with ID : {}", hotelDto.getId());
        return modelMapper.map(hotel, HotelDto.class);
    }

    @Override
    public HotelDto getHotelById(Long id) {
        log.info("Getting the hotel with ID : {}", id);
        Hotel hotel = hotelRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID : " + id));
        User user = getCurrentUser();
        if(!user.equals(hotel.getOwner())){
            throw new UnAuthorisedException("This owner does not own this hotel with id : " + id);
        }
        return modelMapper.map(hotel, HotelDto.class);
    }

    @Override
    public HotelDto updateHotelById(Long id, HotelDto hotelDto) {
        log.info("Updating the hotel with ID : {}", id);
        Hotel hotel = hotelRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID : " + id));
        User user = getCurrentUser();
        if(!user.equals(hotel.getOwner())){
            throw new UnAuthorisedException("This owner does not own this hotel with id : " + id);
        }
        modelMapper.map(hotelDto, hotel);
        hotel.setId(id);
        hotel = hotelRepository.save(hotel);
        return modelMapper.map(hotel, HotelDto.class);
    }

    @Override
    @Transactional
    public void deleteHotelById(Long id) {
        Hotel hotel = hotelRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID : " + id));
        User user = getCurrentUser();
        if(!user.equals(hotel.getOwner())){
            throw new UnAuthorisedException("This owner does not own this hotel with id : " + id);
        }
        // Initializes inventory only once when a hotel is activated.
        for (Room room : hotel.getRooms()) {
            inventoryService.deleteAllInventories(room);
            roomRepository.deleteById(room.getId());
        }
        hotelRepository.deleteById(id);

    }

    @Override
    @Transactional
    public void activateHotel(Long id) {
        log.info("Activating the with ID : {}", id);
        Hotel hotel = hotelRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID : " + id));
        User user = getCurrentUser();
        if(!user.equals(hotel.getOwner())){
            throw new UnAuthorisedException("This owner does not own this hotel with id : " + id);
        }
        // Mark the hotel as active before preparing its inventory.
        hotel.setActive(true);
        // Create inventory records for each room for the next one year.
        for (Room room : hotel.getRooms()) {
            inventoryService.initializeRoomForAYear(room);
        }
    }

    @Override
    public HotelInfoDto getHotelInfoById(Long hotelId) {
        Hotel hotel = hotelRepository
                .findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID : " + hotelId));
        List<RoomDto> rooms = hotel.getRooms()
                .stream()
                .map((element) -> modelMapper.map(element, RoomDto.class))
                .toList();
        return new HotelInfoDto(modelMapper.map(hotel, HotelDto.class), rooms);
    }

    @Override
    public List<HotelDto> getAllHotels() {
        User user = getCurrentUser();
        log.info("Getting all the hotels for this admin user id : {}", getCurrentUser().getId());
        List<Hotel> hotels = hotelRepository.findByOwner(user);
        return hotels
                .stream()
                .map((hotel) ->
                        modelMapper.map(hotel, HotelDto.class))
                .toList();
    }
}
