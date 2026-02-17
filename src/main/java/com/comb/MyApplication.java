package com.comb;

import java.util.List;
import java.util.Scanner;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.comb.service.OddCoverService;

import com.comb.data.AbstractBicliqueCollection;
import com.comb.data.ArrayListBicliqueCollection;
import com.comb.data.TreeSetBiclique;

@SpringBootApplication
public class MyApplication {

    @Autowired
    private OddCoverService oddCoverService;

    public static void main(String args[]) {
        SpringApplication.run(MyApplication.class, args);
    }

    @Bean
    CommandLineRunner run() {
        return args -> {
            Scanner scanner = new Scanner(System.in);
            System.out.println("Enter the number of vertices in the complete graph:");
            int numVertices = scanner.nextInt();
            System.out.println("Enter the number of bicliques:");
            AbstractBicliqueCollection bicliqueCollection = new ArrayListBicliqueCollection();
            int numOfBicliques = scanner.nextInt();
            for (int i = 0; i < numOfBicliques; i++) {
                System.out.println("Enter the size of left and right partitions for biclique " + (i + 1) + ":");
                int leftSize = scanner.nextInt();
                int rightSize = scanner.nextInt();
                TreeSetBiclique biclique = new TreeSetBiclique();
                System.out.println("Enter the vertices for the left partition:");
                for (int j = 0; j < leftSize; j++) {
                    biclique.addVertexLeft(scanner.nextInt());
                }
                System.out.println("Enter the vertices for the right partition:");
                for (int j = 0; j < rightSize; j++) {
                    biclique.addVertexRight(scanner.nextInt());
                }
                bicliqueCollection.addBiclique(biclique);
            }
            oddCoverService
                    .extendOddCoverWithDepth(List.of(bicliqueCollection), numVertices + 1);
        };
    }
}