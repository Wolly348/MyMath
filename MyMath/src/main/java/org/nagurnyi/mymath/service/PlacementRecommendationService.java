package org.nagurnyi.mymath.service;

import lombok.RequiredArgsConstructor;
import org.nagurnyi.mymath.entity.Difficulty;
import org.nagurnyi.mymath.entity.Topic;
import org.nagurnyi.mymath.ml.PlacementModelSingleton;
import org.nagurnyi.mymath.repository.TopicRepository;
import org.springframework.stereotype.Service;
import weka.classifiers.Classifier;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PlacementRecommendationService {

    private final PlacementModelSingleton placementModelSingleton;
    private final TopicRepository topicRepository;

    private static final List<TopicFeature> TOPIC_FEATURES = List.of(
            new TopicFeature("FRACTIONS", "Звичайні та десяткові дроби", "fractionsScore", 6),
            new TopicFeature("PERCENT", "Відношення та відсотки", "percentScore", 6),

            new TopicFeature("ALGEBRA", "Алгебраїчні вирази", "algebraScore", 7),
            new TopicFeature("BASIC_GEOMETRY", "Найпростіші геометричні фігури", "basicGeometryScore", 7),
            new TopicFeature("CIRCLE", "Коло та круг", "circleScore", 7),
            new TopicFeature("TRIANGLES", "Трикутники", "trianglesScore", 7),

            new TopicFeature("FUNCTIONS", "Функціональні залежності", "functionsScore", 8),
            new TopicFeature("RATIONAL_EXPRESSIONS", "Раціональні вирази", "rationalExpressionsScore", 8),
            new TopicFeature("RIGHT_TRIANGLES", "Прямокутні трикутники", "rightTrianglesScore", 8),
            new TopicFeature("QUADRILATERALS", "Чотирикутники", "quadrilateralsScore", 8),
            new TopicFeature("SYSTEMS", "Системи рівнянь з двома змінними", "systemsScore", 8),
            new TopicFeature("QUADRATIC_EQUATIONS", "Квадратні рівняння", "quadraticEquationsScore", 8),

            new TopicFeature("INEQUALITIES", "Нерівності", "inequalitiesScore", 9),
            new TopicFeature("QUADRATIC_FUNCTIONS", "Квадратні функції", "quadraticFunctionsScore", 9),
            new TopicFeature("SEQUENCES", "Числові послідовності", "sequencesScore", 9),
            new TopicFeature("TRIANGLE_SOLVING", "Розв’язування трикутників", "triangleSolvingScore", 9),
            new TopicFeature("COORDINATE_SYSTEM", "Декартова система координат", "coordinateSystemScore", 9),
            new TopicFeature("VECTORS", "Вектори", "vectorsScore", 9),
            new TopicFeature("TRANSFORMATIONS", "Геометричні перетворення", "transformationsScore", 9)
    );

    public Topic predictRecommendedTopic(
            Integer gradeLevel,
            Difficulty difficulty,
            Map<Topic, Integer> totalByTopic,
            Map<Topic, Integer> correctByTopic
    ) {
        try {
            Instances structure = placementModelSingleton.getDatasetHeader();
            Classifier classifier = placementModelSingleton.getClassifier();

            Instance instance = new DenseInstance(structure.numAttributes());
            instance.setDataset(structure);

            instance.setValue(structure.attribute("gradeLevel"), String.valueOf(gradeLevel));
            instance.setValue(structure.attribute("difficulty"), difficulty.name());

            Map<String, Integer> scoreByTopicName = buildScoreByTopicName(totalByTopic, correctByTopic);

            for (TopicFeature feature : TOPIC_FEATURES) {
                if (feature.gradeLevel() > gradeLevel) {
                    instance.setMissing(structure.attribute(feature.attributeName()));
                    continue;
                }

                Integer score = scoreByTopicName.get(feature.topicName());

                if (score == null) {
                    instance.setMissing(structure.attribute(feature.attributeName()));
                } else {
                    instance.setValue(structure.attribute(feature.attributeName()), score);
                }
            }

            instance.setMissing(structure.classAttribute());

            double predictedClassIndex = classifier.classifyInstance(instance);
            String predictedCode = structure.classAttribute().value((int) predictedClassIndex);

            System.out.println("WEKA predicted topic: " + predictedCode);

            String topicName = getTopicNameByCode(predictedCode);

            for (Topic topic : topicRepository.findAll()) {
                if (topic.getName().equals(topicName)) {
                    return topic;
                }
            }

            throw new RuntimeException("Тему не знайдено в базі даних: " + topicName);

        } catch (Exception e) {
            throw new RuntimeException("Помилка класифікації результатів тестування", e);
        }
    }

    private Map<String, Integer> buildScoreByTopicName(
            Map<Topic, Integer> totalByTopic,
            Map<Topic, Integer> correctByTopic
    ) {
        Map<String, Integer> scoreByTopicName = new LinkedHashMap<>();

        for (Topic topic : totalByTopic.keySet()) {
            int total = totalByTopic.getOrDefault(topic, 0);
            int correct = correctByTopic.getOrDefault(topic, 0);

            int score = total == 0 ? 0 : correct * 100 / total;

            scoreByTopicName.put(topic.getName(), score);
        }

        return scoreByTopicName;
    }

    private String getTopicNameByCode(String code) {
        for (TopicFeature feature : TOPIC_FEATURES) {
            if (feature.code().equals(code)) {
                return feature.topicName();
            }
        }

        throw new RuntimeException("Невідомий код теми: " + code);
    }

    private record TopicFeature(
            String code,
            String topicName,
            String attributeName,
            Integer gradeLevel
    ) {
    }
}