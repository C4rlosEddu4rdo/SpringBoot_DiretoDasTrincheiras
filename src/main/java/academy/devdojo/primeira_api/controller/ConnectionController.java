package academy.devdojo.primeira_api.controller;

import academy.devdojo.primeira_api.external.dependency.Connection;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("v1/connection")
@RequiredArgsConstructor
public class ConnectionController {
    private final Connection configuration;

    @GetMapping
    public ResponseEntity<Connection> connections() {
        return new ResponseEntity<>(configuration, HttpStatus.OK);
    }
}
