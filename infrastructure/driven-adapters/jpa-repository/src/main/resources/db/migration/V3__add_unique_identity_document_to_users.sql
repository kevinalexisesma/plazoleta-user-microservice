ALTER TABLE usuarios
    ADD CONSTRAINT uk_usuarios_numero_documento UNIQUE (numero_documento);
