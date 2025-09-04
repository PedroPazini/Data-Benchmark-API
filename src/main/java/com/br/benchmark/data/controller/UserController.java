package com.br.benchmark.data.controller;

import com.br.benchmark.data.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping(path = "/all")
    public ResponseEntity<Object> findFakeUsers(){
        return new ResponseEntity<>(new RestResponse<>(HttpStatus.OK.value(), userService.findAllUsers()), HttpStatus.OK);
    }

}
