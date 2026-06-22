package com.example.GameVault.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.GameVault.model.Juego;
import com.example.GameVault.repository.JuegoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class JuegoService {

    @Autowired
    private JuegoRepository juegoRepository;

    @Autowired
    private Cloudinary cloudinary;

    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/";

    public List<Juego> listarTodos(){
        return juegoRepository.findAll();
    }

    public void guardarJuego(Juego juego, MultipartFile file){
        // Cambiamos la url por defecto para que si falla, use una imagen genérica de internet
        String urlPortada = "https://res.cloudinary.com/demo/image/upload/v1312461204/sample.jpg";

        if(file != null && !file.isEmpty()){
            // CORRECCIÓN: Ahora llamamos formalmente al método de Cloudinary
            urlPortada = guardarImagenCloudinary(file);
        }

        // Se asigna la URL de Cloudinary al objeto juego y se guarda en la BD
        juego.setPortadaUrl(urlPortada);
        juegoRepository.save(juego);
    }

    // Puedes conservar este método por si acaso, aunque ya no lo use guardarJuego
    private String guardarImagenEnLocal(MultipartFile file){
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if(!Files.exists(uploadPath)){
                Files.createDirectories(uploadPath);
            }

            String nombreArchivo = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(nombreArchivo);

            Files.copy(file.getInputStream(), filePath);
            return nombreArchivo;

        } catch (IOException e){
            e.printStackTrace();
            return "default.png";
        }
    }

    private String guardarImagenCloudinary(MultipartFile file){
        try {
            // CORRECCIÓN: Se arregló el typo 'ulpoadResult' por 'uploadResult'
            Map uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.emptyMap());

            // Retorna la URL segura (https) que te da Cloudinary
            return uploadResult.get("secure_url").toString();
        } catch (Exception e){
            e.printStackTrace();
            // Retorno de respaldo en caso de error de conexión con la API
            return "https://res.cloudinary.com/demo/image/upload/v1312461204/sample.jpg";
        }
    }

    public List<Juego> buscarPorTitulo(String titulo){
        if (titulo == null || titulo.trim().isEmpty() ){
            return listarTodos();
        }

        return juegoRepository.findByTituloContainingIgnoreCase(titulo);
    }

    public Juego obtenerJuegoPorId(Long id){
        return juegoRepository.findById(id).orElse(null);
    }

    public void eliminarJuego(Long id){
        juegoRepository.deleteById(id);
    }

    public List<Juego> obtenerJuegosPorUsuario(Long usuarioId){
        return juegoRepository.findByUsuarioId(usuarioId);

    }
}