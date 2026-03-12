package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.*;
import com.opencsv.*;

public class App {

    // ================= Metrics Class =================
    static class Metrics {
        double BCE, accuracy, precision, recall, f1, auc;
        int TP, TN, FP, FN;

        Metrics(double BCE,double accuracy,double precision,
                double recall,double f1,double auc,
                int TP,int TN,int FP,int FN){

            this.BCE=BCE;
            this.accuracy=accuracy;
            this.precision=precision;
            this.recall=recall;
            this.f1=f1;
            this.auc=auc;
            this.TP=TP;
            this.TN=TN;
            this.FP=FP;
            this.FN=FN;
        }
    }

    // ================= MODEL EVALUATION =================
    public static Metrics evaluateModel(String filePath){

        List<String[]> allData;

        try{
            FileReader filereader=new FileReader(filePath);
            CSVReader csvReader=
                    new CSVReaderBuilder(filereader)
                            .withSkipLines(1)
                            .build();

            allData=csvReader.readAll();
        }
        catch(Exception e){
            System.out.println("Error reading "+filePath);
            return null;
        }

        int TP=0,TN=0,FP=0,FN=0;
        double bceSum=0;

        List<Double> positives=new ArrayList<>();
        List<Double> negatives=new ArrayList<>();

        for(String[] row:allData){

            int y_true=Integer.parseInt(row[0]);
            double y_pred=Double.parseDouble(row[1]);

            double eps=1e-15;
            y_pred=Math.max(eps,Math.min(1-eps,y_pred));

            // BCE
            bceSum += y_true*Math.log(y_pred)
                    +(1-y_true)*Math.log(1-y_pred);

            int y_hat=(y_pred>=0.5)?1:0;

            if(y_true==1 && y_hat==1) TP++;
            else if(y_true==0 && y_hat==0) TN++;
            else if(y_true==0 && y_hat==1) FP++;
            else FN++;

            if(y_true==1) positives.add(y_pred);
            else negatives.add(y_pred);
        }

        int N=allData.size();

        double BCE=-bceSum/N;
        double accuracy=(double)(TP+TN)/N;
        double precision=(double)TP/(TP+FP);
        double recall=(double)TP/(TP+FN);
        double f1=2*precision*recall/(precision+recall);

        // ===== AUC ROC =====
        double count=0;
        for(double p:positives){
            for(double n:negatives){
                if(p>n) count+=1;
                else if(p==n) count+=0.5;
            }
        }
        double auc=count/(positives.size()*negatives.size());

        return new Metrics(BCE,accuracy,precision,recall,f1,auc,
                TP,TN,FP,FN);
    }

    // ================= PRINT FORMAT =================
    public static void printResults(String name, Metrics m){

        System.out.println("for "+name);
        System.out.println("\tBCE ="+m.BCE);
        System.out.println("\tConfusion matrix");
        System.out.println("\t\t\ty=1\t\ty=0");
        System.out.println("\t\t y^=1\t"+m.TP+"\t"+m.FP);
        System.out.println("\t\t y^=0\t"+m.FN+"\t"+m.TN);
        System.out.println("\tAccuracy ="+m.accuracy);
        System.out.println("\tPrecision ="+m.precision);
        System.out.println("\tRecall ="+m.recall);
        System.out.println("\tf1 score ="+m.f1);
        System.out.println("\tauc roc ="+m.auc);
    }

    // ================= MAIN =================
    public static void main(String[] args){

        Metrics m1=evaluateModel("model_1.csv");
        Metrics m2=evaluateModel("model_2.csv");
        Metrics m3=evaluateModel("model_3.csv");

        // print ONCE
        printResults("model_1.csv",m1);
        printResults("model_2.csv",m2);
        printResults("model_3.csv",m3);

        Metrics[] models={m1,m2,m3};
        String[] names={"model_1.csv","model_2.csv","model_3.csv"};

        int bestBCE=0,bestAcc=0,bestPrec=0,bestRecall=0,bestF1=0,bestAUC=0;

        for(int i=1;i<3;i++){
            if(models[i].BCE < models[bestBCE].BCE) bestBCE=i;
            if(models[i].accuracy > models[bestAcc].accuracy) bestAcc=i;
            if(models[i].precision > models[bestPrec].precision) bestPrec=i;
            if(models[i].recall > models[bestRecall].recall) bestRecall=i;
            if(models[i].f1 > models[bestF1].f1) bestF1=i;
            if(models[i].auc > models[bestAUC].auc) bestAUC=i;
        }

        System.out.println("According to BCE, The best model is "+names[bestBCE]);
        System.out.println("According to Accuracy, The best model is "+names[bestAcc]);
        System.out.println("According to Precision, The best model is "+names[bestPrec]);
        System.out.println("According to Recall, The best model is "+names[bestRecall]);
        System.out.println("According to F1 score, The best model is "+names[bestF1]);
        System.out.println("According to AUC ROC, The best model is "+names[bestAUC]);
    }
}