package org.example;

// 19. CLASS TUGAS (PENERAPAN OOP)

public class Tugas {

    private String mataKuliah;
    private String namaTugas;
    private String hari;
    private String jam;
    private String deadline;
    private String prioritas;
    private String status;


    // Constructor
    public Tugas(
            String mataKuliah,
            String namaTugas,
            String hari,
            String jam,
            String deadline,
            String prioritas,
            String status
    ) {

        this.mataKuliah = mataKuliah;
        this.namaTugas = namaTugas;
        this.hari = hari;
        this.jam = jam;
        this.deadline = deadline;
        this.prioritas = prioritas;
        this.status = status;

    }


    // Getter dan Setter

    public String getMataKuliah() {
        return mataKuliah;
    }

    public void setMataKuliah(String mataKuliah) {
        this.mataKuliah = mataKuliah;
    }


    public String getNamaTugas() {
        return namaTugas;
    }

    public void setNamaTugas(String namaTugas) {
        this.namaTugas = namaTugas;
    }


    public String getHari() {
        return hari;
    }

    public void setHari(String hari) {
        this.hari = hari;
    }


    public String getJam() {
        return jam;
    }

    public void setJam(String jam) {
        this.jam = jam;
    }


    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }


    public String getPrioritas() {
        return prioritas;
    }

    public void setPrioritas(String prioritas) {
        this.prioritas = prioritas;
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}
