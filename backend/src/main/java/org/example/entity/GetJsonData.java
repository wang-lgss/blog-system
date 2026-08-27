package org.example.entity;


import java.io.BufferedReader;
import java.io.IOException;

public class GetJsonData {
    public static String get(BufferedReader reader){
        StringBuilder sb = new StringBuilder();
        try (reader) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return sb.toString();
    }
}
