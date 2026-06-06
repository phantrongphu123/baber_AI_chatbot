package com.barber.ai.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class HairstyleService {

    public List<Map<String, String>> recommend(String faceShape, String hairType, String hairLength) {
        String faceShapeUpper = faceShape != null ? faceShape.toUpperCase() : "";
        
        if (faceShapeUpper.contains("ROUND") || faceShapeUpper.contains("TRÒN")) {
            return List.of(
                    Map.of("name", "Textured Crop", "difficulty", "Medium", "recommendation", "Cắt ngắn hai bên, để đỉnh dài tạo độ khối giúp khuôn mặt trông dài và góc cạnh hơn."),
                    Map.of("name", "Quiff", "difficulty", "Hard", "recommendation", "Vuốt ngược phần mái lên cao tạo độ bồng, rất hợp để che khuyết điểm mặt tròn.")
            );
        } else if (faceShapeUpper.contains("SQUARE") || faceShapeUpper.contains("VUÔNG")) {
            return List.of(
                    Map.of("name", "Buzz Cut", "difficulty", "Easy", "recommendation", "Kiểu đầu đinh cổ điển, khoe trọn góc cạnh nam tính của xương hàm."),
                    Map.of("name", "Side Part", "difficulty", "Medium", "recommendation", "Chia ngôi 7/3 hoặc 8/2, làm mềm mại phần cứng nhắc của khuôn mặt vuông.")
            );
        } else {
            return List.of(
                    Map.of("name", "Layered Mullet", "difficulty", "Medium", "recommendation", "Phần gáy dài, đỉnh tỉa layer, mang lại vẻ lãng tử hiện đại và tự nhiên."),
                    Map.of("name", "Undercut", "difficulty", "Easy", "recommendation", "Kiểu tóc quốc dân dễ chăm sóc, cạo sát hai bên và linh hoạt tạo kiểu phần đỉnh.")
            );
        }
    }
}
