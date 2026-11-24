
package com.example.bugsdetection;

import android.content.Context;
import android.content.res.AssetFileDescriptor;

import org.json.JSONArray;
import org.json.JSONObject;
import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BugDetector {

    private Interpreter interpreter;
    private Map<String, Integer> vocabulary;
    private String[] labels;
    private int maxLen = 12;

    public BugDetector(Context context) throws Exception {
        loadAssets(context);
    }

    private void loadAssets(Context context) throws Exception {

        // Load vocabulary
        String vocabText = readAsset(context, "buglens_vocab.json");
        JSONObject vocabJson = new JSONObject(vocabText);

        vocabulary = new HashMap<>();

        for (java.util.Iterator<String> it = vocabJson.keys(); it.hasNext();) {
            String word = it.next();
            vocabulary.put(word, vocabJson.getInt(word));
        }

        // Load labels
        String labelsText = readAsset(context, "buglens_labels.json");
        JSONObject labelsJson = new JSONObject(labelsText);

        JSONArray labelArray = labelsJson.getJSONArray("labels");
        labels = new String[labelArray.length()];

        for (int i = 0; i < labelArray.length(); i++) {
            labels[i] = labelArray.getString(i);
        }

        maxLen = labelsJson.getInt("max_len");

        // Load TFLite model
        ByteBuffer modelBuffer = loadModelBuffer(context);
        interpreter = new Interpreter(modelBuffer);
    }

    private String readAsset(Context context, String fileName) throws IOException {
        java.io.InputStream input = context.getAssets().open(fileName);
        java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();

        byte[] buffer = new byte[1024];
        int length;

        while ((length = input.read(buffer)) != -1) {
            output.write(buffer, 0, length);
        }

        input.close();
        return output.toString("UTF-8");
    }

    private ByteBuffer loadModelBuffer(Context context) throws IOException {

        AssetFileDescriptor fileDescriptor =
                context.getAssets().openFd("buglens_model.tflite");

        FileInputStream inputStream =
                new FileInputStream(fileDescriptor.getFileDescriptor());

        FileChannel fileChannel = inputStream.getChannel();

        ByteBuffer buffer = fileChannel.map(
                FileChannel.MapMode.READ_ONLY,
                fileDescriptor.getStartOffset(),
                fileDescriptor.getDeclaredLength()
        );

        inputStream.close();
        fileDescriptor.close();

        return buffer;
    }

    public Result predict(String text) {

        int[][] input = new int[1][maxLen];

        Matcher matcher = Pattern.compile("[a-z]+")
                .matcher(text.toLowerCase(Locale.ROOT));

        int position = 0;

        while (matcher.find() && position < maxLen) {
            String word = matcher.group();
            input[0][position] = vocabulary.containsKey(word)
                    ? vocabulary.get(word)
                    : 0;
            position++;
        }

        float[][] output = new float[1][labels.length];

        interpreter.run(input, output);

        int bestIndex = 0;

        for (int i = 1; i < output[0].length; i++) {
            if (output[0][i] > output[0][bestIndex]) {
                bestIndex = i;
            }
        }

        return new Result(
                labels[bestIndex],
                output[0][bestIndex] * 100
        );
    }

    public void close() {
        if (interpreter != null) {
            interpreter.close();
        }
    }

    public static class Result {
        public String bugType;
        public float confidence;

        public Result(String bugType, float confidence) {
            this.bugType = bugType;
            this.confidence = confidence;
        }
    }
}
