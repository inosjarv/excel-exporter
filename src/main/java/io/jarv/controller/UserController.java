package io.jarv.controller;

import java.time.LocalDate;

import org.apache.poi.ss.usermodel.Workbook;

import io.jarv.service.UserExportService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;

@Path("api/v1/users")
public class UserController {

    private final UserExportService userExportService;

    public UserController(UserExportService userExportService) {
        this.userExportService = userExportService;
    }

    @GET
    @Produces("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @Path("export")
    public Response exportUsers() {
        String filename = "users_export_" + LocalDate.now().toString() + ".xlsx";

        StreamingOutput stream = output -> {
            try (Workbook workbook = userExportService.exportUsers()) {
                workbook.write(output);
            } catch (Exception e) {
                throw new InternalServerErrorException("Failed to write Excel file to response", e);
            }
        };

        return Response.ok(stream)
                .header("Content-Disposition", "attachment; filename=\"" + filename + "\"")
                .build();
    }
}
