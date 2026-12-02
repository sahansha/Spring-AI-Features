package com.sahansha.SpringEcom.service;

import lombok.AllArgsConstructor;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiImageModel;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URL;

@Service
@AllArgsConstructor
public class AiImageGenService {

    private ImageModel imageModel;


    public byte[] generateImage(String imagePrompt) {
        OpenAiImageOptions options = OpenAiImageOptions.builder()
                .model("gpt-image-1-mini")      // or a newer GPT image model
                .n(1)
                .width(1024)
                .height(1024)
                .quality("high")           // "hd" is DALL·E 3 only; use low | medium | high | auto
                .build();                  // no responseFormat

        ImageResponse imageResponse= imageModel.call(new ImagePrompt(imagePrompt,options));
        String b64 = imageResponse.getResult().getOutput().getB64Json();

        try {
            return java.util.Base64.getDecoder().decode(b64);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
