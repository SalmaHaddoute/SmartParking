package smartparking.app;

import smartparking.service.StationnementService;

import java.util.concurrent.CountDownLatch;

public class TestThreads {

    public static void main(String[] args) {

        StationnementService service = new StationnementService();

        Long parkingId = 1L;
        Long[] vehiculesIds = {1L, 2L, 3L, 4L, 5L};

        CountDownLatch pret = new CountDownLatch(vehiculesIds.length);
        CountDownLatch depart = new CountDownLatch(1);

        Thread[] threads = new Thread[vehiculesIds.length];

        for (int i = 0; i < vehiculesIds.length; i++) {

            Long vehiculeId = vehiculesIds[i];

            threads[i] = new Thread(() -> {
                try {
                    pret.countDown();
                    depart.await();

                    System.out.println(
                            "Véhicule " + vehiculeId + " demande une place..."
                    );

                    service.entrerVehiculeSecurise(vehiculeId, parkingId);

                    System.out.println(
                            "Véhicule " + vehiculeId + " : entrée réussie."
                    );

                } catch (Exception e) {
                    System.out.println(
                            "Véhicule " + vehiculeId
                                    + " : entrée refusée - " + e.getMessage()
                    );
                }
            });
        }

        for (Thread thread : threads) {
            thread.start();
        }

        try {
            pret.await();
            depart.countDown();

            for (Thread thread : threads) {
                thread.join();
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\nSimulation terminée.");
    }
}