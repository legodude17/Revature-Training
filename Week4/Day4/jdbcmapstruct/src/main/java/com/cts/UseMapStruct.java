package com.cts;

import org.mapstruct.factory.Mappers;

import com.cts.dto.UserDTO;
import com.cts.mapper.UserMapper;
import com.cts.model.User;

public class UseMapStruct {
    public static void main(String[] args) {
        User user = new User(1, "Malcom", "LastName", "123@numbers.edu");
        // Get Mapper instance
        //Mappers.getMapper(UserMapper.class)	Gets the generated mapper implementation
        UserMapper mapper = Mappers.getMapper(UserMapper.class);
        UserDTO udto = mapper.toDTO(user);
        System.out.println(udto);

        User remapped = mapper.toEntity(udto);
        System.out.println(remapped);
    }
}