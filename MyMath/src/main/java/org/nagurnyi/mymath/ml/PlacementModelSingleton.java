package org.nagurnyi.mymath.ml;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import weka.classifiers.Classifier;
import weka.core.Instances;
import weka.core.SerializationHelper;
import weka.core.converters.ConverterUtils;

import java.io.InputStream;

@Component
public class PlacementModelSingleton {

    private Classifier classifier;
    private Instances datasetHeader;

    @PostConstruct
    public void init() {
        try (
                InputStream modelStream = getClass().getResourceAsStream("/ml/placement_model.model");
                InputStream datasetStream = getClass().getResourceAsStream("/ml/placement_dataset_10000.arff")
        ) {
            if (modelStream == null) {
                throw new RuntimeException("Файл моделі не знайдено: /ml/placement_model.model");
            }

            if (datasetStream == null) {
                throw new RuntimeException("Файл датасету не знайдено: /ml/placement_dataset_10000.arff");
            }

            classifier = (Classifier) SerializationHelper.read(modelStream);

            ConverterUtils.DataSource source = new ConverterUtils.DataSource(datasetStream);
            datasetHeader = source.getDataSet();
            datasetHeader.setClassIndex(datasetHeader.numAttributes() - 1);

            System.out.println("Weka model loaded successfully");
            System.out.println("Dataset header loaded: placement_dataset_10000.arff");

        } catch (Exception e) {
            throw new RuntimeException("Помилка завантаження Weka-моделі", e);
        }
    }

    public Classifier getClassifier() {
        return classifier;
    }

    public Instances getDatasetHeader() {
        return new Instances(datasetHeader, 0);
    }
}
