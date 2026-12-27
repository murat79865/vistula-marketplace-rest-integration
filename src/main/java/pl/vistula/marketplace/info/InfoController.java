package pl.vistula.marketplace.info;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.vistula.marketplace.external.PartnerApiClient;

@RestController
public class InfoController {

    private final String studentId;
    private final String partnerStudentId;
    private final String name;
    private final String version;
    private final PartnerApiClient partner;

    public InfoController(@Value("${app.student-id}") String studentId,
                          @Value("${app.partner-student-id}") String partnerStudentId,
                          @Value("${app.name}") String name,
                          @Value("${app.version}") String version,
                          PartnerApiClient partner) {
        this.studentId = studentId;
        this.partnerStudentId = partnerStudentId;
        this.name = name;
        this.version = version;
        this.partner = partner;
    }

    @GetMapping("/api/info")
    public Map<String, Object> info() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("studentId", studentId);
        body.put("partnerStudentId", partnerStudentId);
        body.put("applicationName", name);
        body.put("version", version);
        body.put("partnerApiUrl", partner.isConfigured() ? partner.getApiUrl() : null);
        return body;
    }
}
