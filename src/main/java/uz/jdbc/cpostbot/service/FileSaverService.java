package uz.jdbc.cpostbot.service;

import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import uz.jdbc.cpostbot.dto.FileApiResponse;

import java.io.File;
import java.io.IOException;

@Service
public class FileSaverService {
    private final RestTemplate restTemplate;
    @Autowired
    public FileSaverService(@Qualifier("fileserver") RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String saveFile(File file) {
        try {
            boolean uploaded = uploadFile(file.getName(), FileUtils.readFileToByteArray(file));
            if (uploaded) {
                return file.getName();
            } else {
                return "$";
            }
        } catch (IOException e) {
            return "$";
        }
    }

    private boolean uploadFile(String filename, byte[] someByteArray) {
        boolean uploaded = false;
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.add("cpost-photo","998916774162");
        MultiValueMap<String, String> fileMap = new LinkedMultiValueMap<>();
        ContentDisposition contentDisposition = ContentDisposition
                .builder("form-data")
                .name("file")
                .filename(filename)
                .build();
        fileMap.add(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString());
        HttpEntity<byte[]> fileEntity = new HttpEntity<>(someByteArray, fileMap);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", fileEntity);

        HttpEntity<MultiValueMap<String, Object>> requestEntity =
                new HttpEntity<>(body, headers);
        try {
            ResponseEntity<FileApiResponse> apiResponseResponseEntity =
                    restTemplate.exchange("http://10.10.0.8:9092/xyz/products",
                            HttpMethod.POST, requestEntity, FileApiResponse.class);
            if (apiResponseResponseEntity.getStatusCode().value() == 200) {
                uploaded = true;
            }
        } catch (HttpClientErrorException ignored) {

        }
        return uploaded;
    }

}
