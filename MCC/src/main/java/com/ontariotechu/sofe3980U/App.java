package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;
import com.opencsv.*;

/**
 * Multiclass Classification Evaluation
 */
public class App 
{
    public static void main(String[] args)
    {
        String filePath = "model.csv";
        List<String[]> allData;

        try{
            FileReader filereader = new FileReader(filePath);
            CSVReader csvReader =
                    new CSVReaderBuilder(filereader)
                            .withSkipLines(1)
                            .build();

            allData = csvReader.readAll();
        }
        catch(Exception e){
            System.out.println("Error reading the CSV file");
            return;
        }

        int numClasses = 5;
        int[][] confusionMatrix = new int[numClasses][numClasses];

        double ceSum = 0;
        int N = 0;

        // ================= PROCESS DATA =================
        for(String[] row : allData){

            int y_true = Integer.parseInt(row[0]); // values 1..5
            double[] probs = new double[numClasses];

            for(int i=0;i<numClasses;i++){
                probs[i] = Double.parseDouble(row[i+1]);
            }

            // ----- Cross Entropy -----
            double eps = 1e-15;
            double p_true = Math.max(eps,
                    Math.min(1-eps, probs[y_true-1]));

            ceSum += Math.log(p_true);

            // ----- Predicted class (argmax) -----
            int predicted = 0;
            double maxProb = probs[0];

            for(int i=1;i<numClasses;i++){
                if(probs[i] > maxProb){
                    maxProb = probs[i];
                    predicted = i;
                }
            }

            // rows = predicted, columns = actual
            confusionMatrix[predicted][y_true-1]++;

            N++;
        }

        double CE = -ceSum / N;

        // ================= PRINT OUTPUT =================
        System.out.println("CE =" + CE);
        System.out.println("Confusion matrix");

        // header row
        System.out.print("\t\t");
        for(int j=1;j<=numClasses;j++){
            System.out.print("y=" + j + "\t");
        }
        System.out.println();

        // matrix rows
        for(int i=0;i<numClasses;i++){
            System.out.print("\ty^=" + (i+1) + "\t");
            for(int j=0;j<numClasses;j++){
                System.out.print(confusionMatrix[i][j] + "\t");
            }
            System.out.println();
        }
    }
}