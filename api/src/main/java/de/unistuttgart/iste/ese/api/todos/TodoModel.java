package de.unistuttgart.iste.ese.api.todos;

import org.jpmml.evaluator.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A class for loading and using a PMML-based Todo classification model.
 */
public class TodoModel {

    private static final Logger logger = LoggerFactory.getLogger(TodoModel.class);
    private Evaluator evaluator;

    /**
     * Constructs a TodoModel instance by loading the PMML model.
     *
     * @param modelPath The file path to the PMML model file.
     */
    public TodoModel(String modelPath) {
        loadModel(modelPath);
    }

    /**
     * Loads the PMML model and initializes the evaluator.
     *
     * @param modelPath The file path to the PMML model file.
     */
    private void loadModel(String modelPath) {
        try {
            this.evaluator = new LoadingModelEvaluatorBuilder()
                    .load(getClass().getClassLoader().getResourceAsStream("model.pmml"))
                    .build();
            this.evaluator.verify();
            logger.info("PMML model loaded successfully.");
        } catch (Exception e) {
            logger.error("Failed to load the PMML model from path: {}", modelPath, e);
            this.evaluator = null;
        }
    }

    /**
     * Predicts the category for a given Todo title.
     *
     * @param todoTitle The title of the Todo item to classify.
     * @return The predicted category (e.g., "private", "work", "unknown").
     */
    public String predictCategory(String todoTitle) {
        if (this.evaluator == null) {
            logger.warn("Evaluator is not initialized. Returning default category.");
            return "unknown";
        }

        // Prepare the input data for the PMML model
        Map<String, Object> inputData = prepareInputData(todoTitle);

        try {
            // Evaluate the input and extract the result
            Map<String, ?> evaluationResults = this.evaluator.evaluate(inputData);
            return parsePrediction(evaluationResults);
        } catch (Exception e) {
            logger.error("Error during model evaluation for title: {}", todoTitle, e);
            return "unknown";
        }
    }

    /**
     * Prepares input data for the PMML model based on the Todo title.
     *
     * @param todoTitle The title of the Todo item.
     * @return A map containing the prepared input data.
     */
    private Map<String, Object> prepareInputData(String todoTitle) {
        Map<String, Object> inputData = new HashMap<>();
        inputData.put("text", todoTitle);
        return inputData;
    }

    /**
     * Parses the prediction results to extract the category.
     *
     * @param results The evaluation results from the PMML model.
     * @return The predicted category as a string.
     */
    private String parsePrediction(Map<String, ?> results) {
        // Retrieve the target and output fields from the model
        List<TargetField> targetFields = this.evaluator.getTargetFields();
        List<OutputField> outputFields = this.evaluator.getOutputFields();

        if (outputFields.isEmpty()) {
            logger.warn("No output fields found. Defaulting to 'unknown'.");
            return "unknown";
        }

        Object predictedValue = results.get(outputFields.get(0).getName());

        if (predictedValue == null) {
            logger.warn("Prediction result is null. Defaulting to 'unknown'.");
            return "unknown";
        }

        // Map the predicted value to category strings
        switch (predictedValue.toString()) {
            case "0":
                return "private";
            case "1":
                return "work";
            default:
                return "unknown";
        }
    }

    /**
     * Unloads the PMML model, releasing resources.
     */
    public void unloadModel() {
        this.evaluator = null;
        logger.info("PMML model evaluator has been unloaded.");
    }
}
