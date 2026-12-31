package kkmkeuangan.util;

import java.util.Scanner;

/**
 * Utilitas CLI untuk membuat hash kata sandi akun pengguna.
 * Jalankan setelah proyek dibangun, gunakan hasilnya untuk UPDATE
 * kolom hash_sandi pada tabel pengguna.
 *
 * Contoh pakai:
 *   java -cp dist/KKMKeuangan.jar kkmkeuangan.util.HashTool
 */
public final class HashTool {

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Kata sandi: ");
            String sandi = sc.nextLine();
            System.out.println("Hash untuk kolom hash_sandi:");
            System.out.println(PasswordUtil.hash(sandi));
        }
    }

    private HashTool() { }
}
