package io.jarv;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.jarv.service.*;
import io.jarv.controller.*;
import io.muserver.MuServerBuilder;
import io.muserver.rest.RestHandlerBuilder;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public Main() {
        var userService = new UserService();
        var excelService = new ExcelService();
        var userExportService = new UserExportService(userService, excelService);
        var userController = new UserController(userExportService);

        var server = MuServerBuilder.httpServer()
                .withHttpPort(10101)
                .addHandler(RestHandlerBuilder.restHandler(userController))
                .start();

        log.info("Server started on port {}", server.uri().getPort());
    }

    public static void main(String[] args) {
        new Main();
    }
}
