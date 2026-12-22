package vsu.cs.oop.task1.galleryoptimizer.PhotoObject;

import ai.onnxruntime.*;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class AIshka implements PhotoClassifier, SimilarPhotoFinder {

    private static final String MODEL_PATH = "models/yolov8n.onnx";
    private static final String LABELS_PATH = "models/coco_labels.json";
    private static final double SIMILARITY_THRESHOLD = 0.85;

    private static final Set<Category> DEFAULT_CATEGORIES = new HashSet<Category>(Category.DEFAULT_ORDER);

    private OrtEnvironment env;
    private OrtSession session;
    private List<String> classes;
    private boolean initialized;
    private boolean initializationFailed;

    private boolean openCvLoaded;

    public AIshka() {
        try {
            nu.pattern.OpenCV.loadLocally();
            openCvLoaded = true;
        } catch (Throwable t) {
            System.err.println("Не удалось загрузить OpenCV: " + t);
        }
    }

    @Override
    public boolean isAvailable() {
        return Files.exists(Paths.get(MODEL_PATH));
    }

    private synchronized void ensureInitialized() {
        if (initialized || initializationFailed) {
            return;
        }
        try {
            env = OrtEnvironment.getEnvironment();
            session = env.createSession(MODEL_PATH, new OrtSession.SessionOptions());
            classes = loadLabelsFromJson(LABELS_PATH);
            initialized = true;
            System.out.println("AIshka инициализирован через ONNX Runtime. Классов: " + classes.size());
        } catch (Exception e) {
            initializationFailed = true;
            System.err.println("Ошибка инициализации ONNX Runtime: " + e.getMessage());
        }
    }

    private List<String> loadLabelsFromJson(String jsonPath) {
        try {
            String content = new String(Files.readAllBytes(Paths.get(jsonPath)));
            List<String> labels = new ArrayList<String>(Collections.nCopies(80, ""));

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

    private List<String> getCOCOFallbackLabels() {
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

    @Override
    public Set<Category> classify(Photo photo) {
        ensureInitialized();
        if (!initialized) {
            return Collections.emptySet();
        }

        try {
            System.out.println("Обработка: " + photo.getName());

            byte[] imageBytes = Files.readAllBytes(photo.getPath());

            java.awt.image.BufferedImage bufferedImage = javax.imageio.ImageIO.read(
                    new java.io.ByteArrayInputStream(imageBytes)
            );

            if (bufferedImage == null) {
                System.err.println("Не удалось декодировать изображение: " + photo.getName());
                return Collections.emptySet();
            }

            float[][][][] inputData = preprocessImage(bufferedImage, 640, 640);
            OnnxTensor inputTensor = OnnxTensor.createTensor(env, inputData);

            Map<String, OnnxTensor> inputs = new HashMap<String, OnnxTensor>();
            inputs.put("images", inputTensor);

            OrtSession.Result result = session.run(inputs);
            OnnxTensor outputTensor = (OnnxTensor) result.get(0);
            float[][][] output = (float[][][]) outputTensor.getValue();

            float[][] predictions = output[0];

            System.out.println("Размер выхода: " + predictions.length + "x" + predictions[0].length);

            Set<String> detectedLabels = new HashSet<String>();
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

            Set<Category> categories = applyTags(photo, detectedLabels);

            inputTensor.close();
            result.close();

            return categories;

        } catch (Exception e) {
            System.err.println("Ошибка обработки фото: " + photo.getPath());
            return Collections.emptySet();
        }
    }

    private float[][][][] preprocessImage(java.awt.image.BufferedImage img, int targetWidth, int targetHeight) {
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

    private Set<Category> applyTags(Photo photo, Set<String> labels) {
        Set<Category> cats = mapToCategories(labels);
        for (Category category : cats) {
            photo.addCategory(category);
        }
        if (!cats.isEmpty()) {
            System.out.println("Теги: " + cats);
        }
        return Collections.unmodifiableSet(cats);
    }

    private Set<Category> mapToCategories(Set<String> labels) {
        Set<Category> result = new HashSet<Category>();

        for (String label : labels) {
            boolean categorized = false;

            if (label.equals("person")) {
                result.add(Category.PEOPLE);
                categorized = true;
            }
            if (label.matches(".*(dog|cat|bird|horse|sheep|cow|elephant|bear|zebra|giraffe).*")) {
                result.add(Category.ANIMALS);
                categorized = true;
            }
            if (label.matches(".*(potted plant|vase|bottle|apple|orange|banana|cake|donut|pizza|sandwich|bowl|cup|fork|knife|spoon|wine glass).*")) {
                result.add(Category.STILL_LIFE);
                categorized = true;
            }
            if (!categorized) {
                result.add(Category.LOCATIONS);
            }
        }

        if (result.isEmpty()) {
            result.add(Category.LOCATIONS);
        }

        return result;
    }

    @Override
    public List<List<Photo>> findSimilarPhotos(List<Photo> photos) {
        if (!openCvLoaded) {
            throw new IllegalStateException("OpenCV недоступен");
        }

        List<Photo> validPhotos = new ArrayList<Photo>();
        List<Mat> histograms = new ArrayList<Mat>();

        for (Photo photo : photos) {
            Mat histogram = computeHistogram(photo.getPath());
            if (histogram != null) {
                validPhotos.add(photo);
                histograms.add(histogram);
            }
        }

        List<List<Photo>> similarGroups = new ArrayList<List<Photo>>();
        try {
            boolean[] processed = new boolean[validPhotos.size()];

            for (int i = 0; i < validPhotos.size(); i++) {
                if (processed[i]) continue;

                List<Photo> group = new ArrayList<Photo>();
                group.add(validPhotos.get(i));
                processed[i] = true;

                for (int j = i + 1; j < validPhotos.size(); j++) {
                    if (processed[j]) continue;

                    double similarity = compareHistograms(histograms.get(i), histograms.get(j));
                    if (similarity >= SIMILARITY_THRESHOLD) {
                        group.add(validPhotos.get(j));
                        processed[j] = true;
                    }
                }

                if (group.size() > 1) {
                    similarGroups.add(group);
                }
            }
        } finally {
            for (Mat histogram : histograms) {
                histogram.release();
            }
        }

        return similarGroups;
    }

    private Mat computeHistogram(Path path) {
        byte[] bytes;
        try {
            bytes = Files.readAllBytes(path);
        } catch (IOException e) {
            return null;
        }

        Mat img = Imgcodecs.imdecode(new MatOfByte(bytes), Imgcodecs.IMREAD_COLOR);
        if (img.empty()) {
            img.release();
            return null;
        }

        Mat resized = new Mat();
        Mat hsv = new Mat();
        Mat hist = new Mat();
        try {
            Imgproc.resize(img, resized, new Size(256, 256));
            Imgproc.cvtColor(resized, hsv, Imgproc.COLOR_BGR2HSV);
            Imgproc.calcHist(
                    Collections.singletonList(hsv),
                    new MatOfInt(0, 1, 2),
                    new Mat(),
                    hist,
                    new MatOfInt(8, 8, 8),
                    new MatOfFloat(0, 180, 0, 256, 0, 256)
            );
            Core.normalize(hist, hist, 0, 1, Core.NORM_MINMAX);
            return hist;
        } finally {
            img.release();
            resized.release();
            hsv.release();
        }
    }

    private double compareHistograms(Mat hist1, Mat hist2) {
        return Imgproc.compareHist(hist1, hist2, Imgproc.CV_COMP_CORREL);
    }

    @Override
    public Set<Category> getCategories() {
        Set<Category> categories = new HashSet<Category>();
        for (Category category : DEFAULT_CATEGORIES) {
            categories.add(new Category(category.getName()));
        }
        return Collections.unmodifiableSet(categories);
    }
}
