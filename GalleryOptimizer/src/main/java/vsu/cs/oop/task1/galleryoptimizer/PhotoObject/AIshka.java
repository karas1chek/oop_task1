package vsu.cs.oop.task1.galleryoptimizer.PhotoObject;

import ai.onnxruntime.*;
import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.CATEGORIES;
import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.Photo;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class AIshka {

    private static OrtEnvironment env;
    private static OrtSession session;
    private static List<String> classes;
    private static boolean isInitialized = false;

    public static void initialize(String modelPath, String labelsPath) {
        if (isInitialized) return;
        try {
            env = OrtEnvironment.getEnvironment();
            session = env.createSession(modelPath, new OrtSession.SessionOptions());
            classes = loadLabelsFromJson(labelsPath);
            isInitialized = true;
            System.out.println("AIshka инициализирован через ONNX Runtime. Классов: " + classes.size());
        } catch (OrtException e) {
            System.err.println("Ошибка инициализации ONNX Runtime: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static List<String> loadLabelsFromJson(String jsonPath) {
        try {
            String content = new String(Files.readAllBytes(Paths.get(jsonPath)));
            List<String> labels = new ArrayList<>(Collections.nCopies(80, ""));

            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\"(\\d+)\\s*\":\\s*\"([^\"]+)\"");
            java.util.regex.Matcher matcher = pattern.matcher(content);

            while (matcher.find()) {
                int index = Integer.parseInt(matcher.group(1));
                String label = matcher.group(2).trim().toLowerCase();
                if (index >= 0 && index < 80) {
                    labels.set(index, label);
                }
            }

            if (labels.get(0).isEmpty()) {
                return getCOCOFallbackLabels();
            }
            return labels;
        } catch (Exception e) {
            System.err.println("Ошибка загрузки лейблов: " + e.getMessage());
            return getCOCOFallbackLabels();
        }
    }

    private static List<String> getCOCOFallbackLabels() {
        return Arrays.asList(
                "person", "bicycle", "car", "motorcycle", "airplane", "bus", "train", "truck", "boat",
                "traffic light", "fire hydrant", "stop sign", "parking meter", "bench", "bird", "cat",
                "dog", "horse", "sheep", "cow", "elephant", "bear", "zebra", "giraffe", "backpack",
                "umbrella", "handbag", "tie", "suitcase", "frisbee", "skis", "snowboard", "sports ball",
                "kite", "baseball bat", "baseball glove", "skateboard", "surfboard", "tennis racket",
                "bottle", "wine glass", "cup", "fork", "knife", "spoon", "bowl", "banana", "apple",
                "sandwich", "orange", "broccoli", "carrot", "hot dog", "pizza", "donut", "cake", "chair",
                "couch", "potted plant", "bed", "dining table", "toilet", "tv", "laptop", "mouse",
                "remote", "keyboard", "cell phone", "microwave", "oven", "toaster", "sink", "refrigerator",
                "book", "clock", "vase", "scissors", "teddy bear", "hair drier", "toothbrush"
        );
    }

    public static void classify(Photo photo) {
        if (!isInitialized) return;

        try {
            System.out.println("Обработка: " + photo.getName());

            byte[] imageBytes = Files.readAllBytes(photo.getPath());

            java.awt.image.BufferedImage bufferedImage = javax.imageio.ImageIO.read(
                    new java.io.ByteArrayInputStream(imageBytes)
            );

            if (bufferedImage == null) {
                System.err.println("Не удалось декодировать изображение: " + photo.getName());
                return;
            }

            float[][][][] inputData = preprocessImage(bufferedImage, 640, 640);
            OnnxTensor inputTensor = OnnxTensor.createTensor(env, inputData);

            Map<String, OnnxTensor> inputs = new HashMap<>();
            inputs.put("images", inputTensor);

            OrtSession.Result result = session.run(inputs);
            OnnxTensor outputTensor = (OnnxTensor) result.get(0);
            float[][][] output = (float[][][]) outputTensor.getValue();

            float[][] predictions = output[0];

            System.out.println("Размер выхода: " + predictions.length + "x" + predictions[0].length);

            Set<String> detectedLabels = new HashSet<>();
            int numClasses = 80;
            int numPredictions = predictions[0].length;

            for (int j = 0; j < numPredictions; j++) {
                float maxScore = 0;
                int maxClassId = -1;

                for (int c = 0; c < numClasses; c++) {
                    float score = predictions[4 + c][j];
                    if (score > maxScore) {
                        maxScore = score;
                        maxClassId = c;
                    }
                }

                if (maxScore > 0.5 && maxClassId < classes.size()) {
                    String label = classes.get(maxClassId);
                    if (label != null && !label.isEmpty()) {
                        detectedLabels.add(label);
                        System.out.println("Найдено: " + label + " (уверенность: " + String.format("%.1f", maxScore * 100) + "%)");
                    }
                }
            }

            if (detectedLabels.isEmpty()) {
                System.out.println("Объекты не найдены");
            }

            applyTags(photo, detectedLabels);

            inputTensor.close();
            result.close();

        } catch (Exception e) {
            System.err.println("Ошибка обработки фото: " + photo.getPath());
            e.printStackTrace();
        }
    }

    private static float[][][][] preprocessImage(java.awt.image.BufferedImage img, int targetWidth, int targetHeight) {
        java.awt.image.BufferedImage scaled = new java.awt.image.BufferedImage(
                targetWidth, targetHeight, java.awt.image.BufferedImage.TYPE_INT_RGB
        );
        java.awt.Graphics2D g = scaled.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(img, 0, 0, targetWidth, targetHeight, null);
        g.dispose();

        float[][][][] data = new float[1][3][targetHeight][targetWidth];

        for (int y = 0; y < targetHeight; y++) {
            for (int x = 0; x < targetWidth; x++) {
                int rgb = scaled.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int gr = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                data[0][0][y][x] = r / 255.0f;
                data[0][1][y][x] = gr / 255.0f;
                data[0][2][y][x] = b / 255.0f;
            }
        }

        return data;
    }

    private static void applyTags(Photo photo, Set<String> labels) {
        Set<CATEGORIES> cats = mapToCategories(labels);

        cats.forEach(photo::addCategory);

        if (!cats.isEmpty()) {
            System.out.println("Теги: " + cats);
        }
    }

    private static Set<CATEGORIES> mapToCategories(Set<String> labels) {
        Set<CATEGORIES> result = new HashSet<>();

        for (String label : labels) {
            boolean categorized = false;

            if (label.equals("person")) {
                result.add(CATEGORIES.PEOPLE);
                categorized = true;
            }
            if (label.matches(".*(dog|cat|bird|horse|sheep|cow|elephant|bear|zebra|giraffe).*")) {
                result.add(CATEGORIES.ANIMAL);
                categorized = true;
            }
            if (label.matches(".*(potted plant|vase|bottle|apple|orange|banana|cake|donut|pizza|sandwich|bowl|cup|fork|knife|spoon|wine glass).*")) {
                result.add(CATEGORIES.NATURMORT);
                categorized = true;
            }
            if (!categorized) {
                result.add(CATEGORIES.LOCATION);
            }
        }

        if (result.isEmpty()) {
            result.add(CATEGORIES.LOCATION);
        }

        return result;
    }
}