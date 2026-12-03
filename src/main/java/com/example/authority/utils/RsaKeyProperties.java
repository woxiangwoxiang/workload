package com.example.authority.utils;


import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;

@Component
@Data
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class RsaKeyProperties {

    private  PrivateKey privateKey;
    private  PublicKey publicKey;
    private String publicKeyStr;

    @PostConstruct
    public void init() {
        try {
            KeyPair keyPair = RSAUtil.generateKeyPair();
            privateKey = keyPair.getPrivate();
            publicKey = keyPair.getPublic();
            publicKeyStr = Base64.getEncoder().encodeToString(publicKey.getEncoded());
            log.warn("RSA 密钥对已生成！");
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate RSA key pair", e);
        }
    }


}
