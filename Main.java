import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.*;

public class Main{
    public static void main(String[] args) {
        String outFile1 = "out1.txt";
        String outFile2 = "out2.txt";
        String inFile1 = "copy1.txt";
        String inFile2 = "copy2.txt";

        try {
            long startPos = System.currentTimeMillis();
            sequentialCopy(outFile1, inFile1, outFile2, inFile2);
            long endPos = System.currentTimeMillis();
            System.out.println(" Последовательное копирование заняло: " +
                    (endPos - startPos) + " мс");

            long startPar = System.currentTimeMillis();
            ExecutorService executor = Executors.newFixedThreadPool(2);
            executor.submit(() -> {
                try {
                    copyFile(outFile1, "copy_par1.txt");
                } catch (IOException e) {
                    System.err.println("Ошибка копирования файла: copy_par1.txt");
                    e.printStackTrace();
                }
            });
            executor.submit(() -> {
                try {
                    copyFile(outFile2, "copy_par2.txt");
                } catch (IOException e) {
                    System.err.println("Ошибка копирования файла: copy_par2.txt");
                    e.printStackTrace();
                }
            });

            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.MINUTES);
            long endPar = System.currentTimeMillis();
            System.out.println(" Параллельное копирование заняло: " +
                    (endPar - startPar) + " мс");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void copyFile(String out, String in) throws IOException {
        Files.copy(new File(out).toPath(), new File(in).toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public static void sequentialCopy(String outFile1, String inFile1, String outFile2, String inFile2) throws IOException {
        copyFile(outFile1, inFile1);
        copyFile(outFile2, inFile2);
    }

    public static void parallelCopy(String outFile1, String inFile1, String outFile2, String inFile2)
            throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(2);

        Callable<Void> task1 = () -> {
            copyFile(outFile1, inFile1);
            return null;
        };

        Callable<Void> task2 = () -> {
            copyFile(outFile2, inFile2);
            return null;
        };

        Future<Void> f1 = executor.submit(task1);
        Future<Void> f2 = executor.submit(task2);

        f1.get();
        f2.get();
        executor.shutdown();
    }
}