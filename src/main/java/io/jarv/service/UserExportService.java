package io.jarv.service;

import org.apache.poi.ss.usermodel.Workbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserExportService {
    private static final Logger log = LoggerFactory.getLogger(UserExportService.class);

    private final UserService userService;
    private final ExcelService excelService;

    public UserExportService(UserService userService, ExcelService excelService) {
        this.userService = userService;
        this.excelService = excelService;
    }

    public Workbook exportUsers() {
        log.info("Exporting users...");
        var users = userService.getUsers();
        var headers = userService.getUserHeaders();
        var workbook = excelService.generateExcel(users, headers);
        return workbook;
    }
}
