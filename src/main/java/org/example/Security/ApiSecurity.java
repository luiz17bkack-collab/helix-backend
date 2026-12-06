package org.example.Security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.example.Model.Conta;
import org.example.Service.LoginService;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ApiSecurity implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(new HandlerInterceptor() {

            @Override
            public boolean preHandle(
                    HttpServletRequest req,
                    HttpServletResponse res,
                    Object handler) {

                if ("OPTIONS".equals(req.getMethod())) {
                    return true;
                }

                Conta conta = LoginService.exigir(
                        req.getHeader("Authorization")
                );

                String path = req.getServletPath();

                if (
                        path.equals("/clientes") ||
                                path.startsWith("/clientes/")
                ) {

                    if (!conta.administrador()) {

                        throw LoginService.erro(
                                HttpStatus.FORBIDDEN,
                                "Acesso exclusivo do administrador."
                        );
                    }
                }

                if (path.equals("/funcionarios/disponiveis")
                        && "GET".equalsIgnoreCase(req.getMethod())) {

                    req.setAttribute("conta", conta);

                    return true;
                }

                if ("cliente".equals(conta.tipo()) &&
                        !(path.equals("/carros") ||
                                path.startsWith("/carros/") ||
                                path.equals("/ordens") ||
                                path.startsWith("/ordens/"))) {

                    throw LoginService.erro(
                            HttpStatus.FORBIDDEN,
                            "Acesso exclusivo de funcionário."
                    );
                }

                if (path.equals("/funcionarios") ||
                        path.startsWith("/funcionarios/")) {

                    if (!conta.administrador()) {

                        throw LoginService.erro(
                                HttpStatus.FORBIDDEN,
                                "Acesso exclusivo do administrador."
                        );
                    }
                }

                req.setAttribute("conta", conta);

                return true;
            }

        }).addPathPatterns(

                "/carros",
                "/carros/**",

                "/ordens",
                "/ordens/**",

                "/pecas",
                "/pecas/**",

                "/servicos",
                "/servicos/**",

                "/servico-peca",
                "/servico-peca/**",

                "/clientes",
                "/clientes/**",

                "/funcionarios",
                "/funcionarios/**"
        );
    }
}