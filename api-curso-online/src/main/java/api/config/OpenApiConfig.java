package api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiDoProjeto() {
        return new OpenAPI()
                .info(new Info()
                        .title("EduBeans API")
                        .version("Etapa 1")
                        .description("""
                            ## Projeto Final — Backend (SATC)

                            **Tema:** Educação e Aprendizagem

                            API REST para um Ambiente Virtual de Aprendizagem
                            institucional, destinado ao gerenciamento acadêmico
                            e à execução do ensino nas modalidades EAD e REMOTO.

                            ### Funcionalidades

                            - Gerenciamento de usuários e papéis;
                            - Autenticação e verificação de e-mail;
                            - Gerenciamento de cursos e disciplinas;
                            - Organização da grade dos cursos;
                            - Gerenciamento de turmas e matrículas.

                            ### Segurança — Carta C4: Guardião

                            Autenticação baseada em JWT Bearer Token
                            e controle de acesso baseado em papéis.

                            ### Contrato da API

                            Os corpos de requisição e resposta utilizam DTOs.
                            Os erros 400 e 404 seguem o formato `ErroDTO`.
                            """))
                .components(new Components()
                        .addSecuritySchemes(
                                "bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description(
                                            "Token JWT obtido pelo endpoint "
                                            + "POST /auth/login."
                                        )
                        ));
    }
}