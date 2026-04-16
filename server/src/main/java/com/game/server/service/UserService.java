package com.game.server.service;

import com.game.common.entity.User;
import com.game.server.repository.UserEntity;
import com.game.server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    
    @Transactional(readOnly = true)
    public User findOrCreateUser(String username) {
        UserEntity entity = userRepository.findByName(username).orElse(null);
        
        if (entity == null) {
            entity = new UserEntity();
            entity.setName(username);
            entity.setFileName("resource/photo/1.jpg");
            entity.setWinNum(0);
            entity.setLoseNum(0);
            entity.setTiedNum(0);
            entity = userRepository.save(entity);
            log.info("创建新用户: {}", username);
        }
        
        return convertToDomain(entity);
    }
    
    @Transactional(readOnly = true)
    public User findUser(String username) {
        UserEntity entity = userRepository.findByName(username).orElse(null);
        return entity != null ? convertToDomain(entity) : null;
    }
    
    @Transactional
    public void incrementWin(String username) {
        userRepository.findByName(username).ifPresent(user -> {
            user.setWinNum(user.getWinNum() + 1);
            userRepository.save(user);
            log.debug("用户 {} 胜利次数+1", username);
        });
    }
    
    @Transactional
    public void incrementLose(String username) {
        userRepository.findByName(username).ifPresent(user -> {
            user.setLoseNum(user.getLoseNum() + 1);
            userRepository.save(user);
            log.debug("用户 {} 失败次数+1", username);
        });
    }
    
    @Transactional
    public void updateAvatar(String username, String fileName) {
        userRepository.findByName(username).ifPresent(user -> {
            user.setFileName(fileName);
            userRepository.save(user);
            log.debug("用户 {} 更新头像", username);
        });
    }
    
    private User convertToDomain(UserEntity entity) {
        return User.builder()
                .name(entity.getName())
                .fileName(entity.getFileName())
                .winNum(entity.getWinNum())
                .loseNum(entity.getLoseNum())
                .tiedNum(entity.getTiedNum())
                .build();
    }
}
