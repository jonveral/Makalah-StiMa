import java.util.Random;

public class MTBCEpigeneticSearch {

    // 1. Pembangkitan Data Genomik Latar Belakang
    public static String generateGenomicData(int length) {
        char[] chars = {'A', 'C', 'G', 'T'};
        StringBuilder sb = new StringBuilder(length);
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            sb.append(chars[random.nextInt(chars.length)]);
        }
        return sb.toString();
    }

    // 2. Implementasi Algoritma Naive (Brute-Force)
    public static int brute(String text, String pattern) {
        int n = text.length();
        int m = pattern.length();
        int j;
        for (int i = 0; i <= (n - m); i++) {
            j = 0;
            while ((j < m) && (text.charAt(i + j) == pattern.charAt(j))) {
                j++;
            }
            if (j == m) return i; // match at i
        }
        return -1; // no match
    }

    // 3. Boyer-Moore: Pembentukan Last Occurrence Table
    public static int[] buildLast(String pattern) {
        int[] last = new int[128]; // ASCII char set
        for (int i = 0; i < 128; i++) {
            last[i] = -1; // initialize array
        }
        for (int i = 0; i < pattern.length(); i++) {
            last[pattern.charAt(i)] = i;
        }
        return last;
    }

    // 4. Boyer-Moore: Penelusuran Utama (Character Jump & Looking-Glass)
    public static int bmMatch(String text, String pattern) {
        int[] last = buildLast(pattern);
        int n = text.length();
        int m = pattern.length();
        int i = m - 1;

        if (i > n - 1) return -1;

        int j = m - 1;
        do {
            if (pattern.charAt(j) == text.charAt(i)) {
                if (j == 0) return i; // match
                else {
                    i--;
                    j--;
                }
            } else {
                int lo = last[text.charAt(i)];
                i = i + m - Math.min(j, 1 + lo);
                j = m - 1;
            }
        } while (i <= n - 1);
        return -1; // no match
    }

    public static void main(String[] args) {
        int N = 1000000;
        System.out.println("Membuat " + N + " sekuens data genomik klinis\n");
        String dnaText = generateGenomicData(N);

        // Menyiapkan 4 skenario motif sesuai makalah
        String[] motifs = {
            "CTCCAG",                   // m = 6 (Motif Epigenetik Lineage 4)
            generateGenomicData(30),    // m = 30
            generateGenomicData(60),    // m = 60
            generateGenomicData(150)    // m = 150
        };

        String[] titles = {
            "Motif Metilasi MTBC m = 6 (CTCCAG - Lineage 4)",
            "Sekuens Transkrip m = 30",
            "Sekuens Transkrip m = 60",
            "Fragmen Regulator m = 150"
        };

        // Eksekusi setiap skenario
        for (int k = 0; k < motifs.length; k++) {
            String motif = motifs[k];
            int mLen = motif.length();

            // Menginjeksi motif ke dalam teks pada indeks 850.000 agar pencarian memakan waktu
            String testText = dnaText.substring(0, 850000) + motif + dnaText.substring(850000 + mLen);

            System.out.println("Pengujian " + titles[k]);

            // Menguji Algoritma Naive
            long startNaive = System.nanoTime();
            int naiveRes = brute(testText, motif);
            long endNaive = System.nanoTime();
            double waktuNaive = (endNaive - startNaive) / 1_000_000_000.0;

            // Menguji Algoritma Boyer-Moore
            long startBm = System.nanoTime();
            int bmRes = bmMatch(testText, motif);
            long endBm = System.nanoTime();
            double waktuBm = (endBm - startBm) / 1_000_000_000.0;

            // Format dan Cetak Hasil
            System.out.println("Hasil Pencarian Identik? : " + (naiveRes == bmRes && naiveRes != -1));
            System.out.printf("Waktu Naive              : %.5f detik\n", waktuNaive);
            System.out.printf("Waktu Boyer-Moore        : %.5f detik\n", waktuBm);
            
            if (waktuBm > 0) {
                System.out.printf("Faktor Percepatan BM     : %.1fx lebih cepat\n\n", (waktuNaive / waktuBm));
            } else {
                System.out.println("Faktor Percepatan BM     : (Terlalu cepat untuk diukur)\n\n");
            }
        }
    }
}