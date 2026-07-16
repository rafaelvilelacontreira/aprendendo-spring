package com.rafael.aprendendo_spring.business;


import com.rafael.aprendendo_spring.infrastructure.entity.Usuario;
import com.rafael.aprendendo_spring.infrastructure.exceptions.ConflictException;
import com.rafael.aprendendo_spring.infrastructure.exceptions.ResourceNotFoundException;
import com.rafael.aprendendo_spring.infrastructure.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

//Service vai fazer as regras de negócio
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    //metodo responsavel por salvar os usuarios
    public Usuario salvarUsuario(Usuario usuario) {
        //fazendo excecoes
        try { //verifica se esse email já não existe
            emailExiste(usuario.getEmail());
           usuario.setSenha( passwordEncoder.encode(usuario.getSenha()));
            return usuarioRepository.save(usuario);//os dados do usuário que agente criou
        } catch (ConflictException e) {
            throw new ConflictException("Email já cadastrado." + e.getCause());
        }
    }

    //esse metodo e responsavel por verificar se o email ja existe e se nao existir ele cria uma exception
    public void emailExiste(String email) {
        try{
            boolean existe = verificaEmailExistente(email);
            if(existe){
                throw new ConflictException("Email já cadastrado." + email);
            }
        }catch (ConflictException e){
            throw new ConflictException("Email já cadastrado." + e.getCause());
        }
    }

    //metodo que  chama nosso email na repository
    public boolean verificaEmailExistente(String email){
        return usuarioRepository.existsByEmail(email);
    }

    public Usuario buscarUsuarioPorEmail (String email) {
        return usuarioRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Email não encontrado" + email));
    }

    public void deletarUsuarioPorEmail(String email) {
        usuarioRepository.deleteByEmail(email);
    }
}
