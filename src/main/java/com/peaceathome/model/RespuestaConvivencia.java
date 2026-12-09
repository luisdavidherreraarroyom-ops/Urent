package com.peaceathome.model;

import java.time.LocalDateTime;

public class RespuestaConvivencia {
    private int idRespuesta;
    private int idUsuario;
    private int p1Horarios;
    private int p2Orden;
    private int p3Visitas;
    private int p4Mascotas;
    private int p5Fumar;
    private LocalDateTime fechaActualizacion;

    public RespuestaConvivencia() {
    }

    public RespuestaConvivencia(int idUsuario, int p1Horarios, int p2Orden, int p3Visitas, int p4Mascotas, int p5Fumar) {
        this.idUsuario = idUsuario;
        this.p1Horarios = p1Horarios;
        this.p2Orden = p2Orden;
        this.p3Visitas = p3Visitas;
        this.p4Mascotas = p4Mascotas;
        this.p5Fumar = p5Fumar;
    }

    public int getIdRespuesta() {
        return idRespuesta;
    }

    public void setIdRespuesta(int idRespuesta) {
        this.idRespuesta = idRespuesta;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getP1Horarios() {
        return p1Horarios;
    }

    public void setP1Horarios(int p1Horarios) {
        this.p1Horarios = p1Horarios;
    }

    public int getP2Orden() {
        return p2Orden;
    }

    public void setP2Orden(int p2Orden) {
        this.p2Orden = p2Orden;
    }

    public int getP3Visitas() {
        return p3Visitas;
    }

    public void setP3Visitas(int p3Visitas) {
        this.p3Visitas = p3Visitas;
    }

    public int getP4Mascotas() {
        return p4Mascotas;
    }

    public void setP4Mascotas(int p4Mascotas) {
        this.p4Mascotas = p4Mascotas;
    }

    public int getP5Fumar() {
        return p5Fumar;
    }

    public void setP5Fumar(int p5Fumar) {
        this.p5Fumar = p5Fumar;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}