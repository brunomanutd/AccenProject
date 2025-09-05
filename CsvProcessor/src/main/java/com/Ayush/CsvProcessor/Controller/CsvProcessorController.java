package com.Ayush.CsvProcessor.Controller;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/csv")
public class CsvProcessorController {

    @PostMapping("/square")
    public ResponseEntity<byte[]>processCSV(@RequestParam("file")MultipartFile file){
        try (
                Reader reader = new InputStreamReader(file.getInputStream());
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                Writer writer = new OutputStreamWriter(outputStream)
        ) {
            CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader());
            List<CSVRecord> records = parser.getRecords();
            Map<String, Integer> headerMap = parser.getHeaderMap();

            List<String> headers = new ArrayList<>(headerMap.keySet());
            headers.add("computedResult");

            CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader(headers.toArray(new String[0])));

            for (CSVRecord record : records) {
                String input = record.get("inputValue");
                int value;
                String result;

                try {
                    value = Integer.parseInt(input);
                    result = String.valueOf(value * value);
                } catch (NumberFormatException e) {
                    result = "INVALID";
                }

                List<String> row = new ArrayList<>();
                for (String header : headerMap.keySet()) {
                    row.add(record.get(header));
                }
                row.add(result);

                printer.printRecord(row);
            }

            printer.flush();

            byte[] csvBytes = outputStream.toByteArray();

            HttpHeaders headersOut = new HttpHeaders();
            headersOut.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headersOut.setContentDisposition(ContentDisposition.builder("attachment")
                    .filename("squared.csv")
                    .build());

            return new ResponseEntity<>(csvBytes, headersOut, HttpStatus.OK);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
