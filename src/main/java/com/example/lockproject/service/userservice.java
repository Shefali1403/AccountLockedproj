package com.example.lockproject.service;

import com.example.lockproject.entity.User;
import com.example.lockproject.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class userservice {
    private final int Max_Attempts=3;
    private final int LOCK_TIME=10;
    private final UserRepository repository;
    public userservice(UserRepository repository){
        this.repository=repository;
    }
    public void increasedAttempts(User user){
        user.setFailedAttempts((user.getFailedAttempts())+1);
        if(user.getFailedAttempts()>=Max_Attempts){
            user.setAccountNonLocked(false);
            user.setLockTime(LocalDateTime.now());
        }
        repository.save(user);
    }
    public void resetAttempts(User user){
        user.setFailedAttempts((0));
        repository.save(user);
    }
    public boolean unlockIfExpired(User user){
        if(user.getLockTime()==null)return false;
        if(user.getLockTime().plusMinutes(LOCK_TIME).isBefore(LocalDateTime.now())){
            user.setAccountNonLocked(true);
            user.setFailedAttempts(0);
            user.setLockTime(null);
            repository.save(user);
            return true;
        }
        return false;
    }
}
