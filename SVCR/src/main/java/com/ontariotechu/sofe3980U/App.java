package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;

import com.ontariotechu.sofe3980U.App.Metrics;
import com.opencsv.*;

/**
 * Evaluate Single Variable Continuous Regression
 */
public class App 
{
    // Class to store results
    static class Metrics {
        double MSE;
        double MAE;
        double MARE;

        Metrics(double mse, double mae, double mare){
            this.MSE = mse;
            this.MAE = mae;
            this.MARE = mare;
        }
    }

    // Function to evaluate one CSV file
    public static Metrics evaluateModel(String filePath) {

        FileReader filereader;
        List<String[]> allData;

        try {
            filereader = new FileReader(filePath);
            CSVReader csvReader =
                    new CSVReaderBuilder(filereader)
                    .withSkipLines(1)
                    .build();
            allData = csvReader.readAll();
        }
        catch(Exception e){
            System.out.println("Error reading: " + filePath);
            return new Metrics(0,0,0);
        }

        double sumSquaredError = 0;
        double sumAbsoluteError = 0;
        double sumAbsoluteRelativeError = 0;

        int n = 0;

        for(String[] row : allData){

            double y_true = Double.parseDouble(row[0]);
            double y_pred = Double.parseDouble(row[1]);

            double error = y_true - y_pred;

            sumSquaredError += Math.pow(error, 2);
            sumAbsoluteError += Math.abs(error);

            if(y_true != 0){
                sumAbsoluteRelativeError += Math.abs(error / y_true);
            }

            n++;
        }

        double MSE = sumSquaredError / n;
        double MAE = sumAbsoluteError / n;
        double MARE = sumAbsoluteRelativeError / n;

        return new Metrics(MSE, MAE, MARE);
    }

    public static void main(String[] args)
    {
        String model1 = "model_1.csv";
        String model2 = "model_2.csv";
        String model3 = "model_3.csv";

        Metrics m1 = evaluateModel(model1);
        Metrics m2 = evaluateModel(model2);
        Metrics m3 = evaluateModel(model3);

        // Print results (required format)
        System.out.println("for model_1.csv");
        System.out.println("\tMSE =" + m1.MSE);
        System.out.println("\tMAE =" + m1.MAE);
        System.out.println("\tMARE =" + m1.MARE);

        System.out.println("for model_2.csv");
        System.out.println("\tMSE =" + m2.MSE);
        System.out.println("\tMAE =" + m2.MAE);
        System.out.println("\tMARE =" + m2.MARE);

        System.out.println("for model_3.csv");
        System.out.println("\tMSE =" + m3.MSE);
        System.out.println("\tMAE =" + m3.MAE);
        System.out.println("\tMARE =" + m3.MARE);

        // Determine best models (minimum values)
        String bestMSE = model1;
        double minMSE = m1.MSE;

        if(m2.MSE < minMSE){ minMSE = m2.MSE; bestMSE = model2; }
        if(m3.MSE < minMSE){ minMSE = m3.MSE; bestMSE = model3; }

        String bestMAE = model1;
        double minMAE = m1.MAE;

        if(m2.MAE < minMAE){ minMAE = m2.MAE; bestMAE = model2; }
        if(m3.MAE < minMAE){ minMAE = m3.MAE; bestMAE = model3; }

        String bestMARE = model1;
        double minMARE = m1.MARE;

        if(m2.MARE < minMARE){ minMARE = m2.MARE; bestMARE = model2; }
        if(m3.MARE < minMARE){ minMARE = m3.MARE; bestMARE = model3; }

        // Final comparison output
        System.out.println("According to MSE, The best model is " + bestMSE);
        System.out.println("According to MAE, The best model is " + bestMAE);
        System.out.println("According to MARE, The best model is " + bestMARE);
    }
}