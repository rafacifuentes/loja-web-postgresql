<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="pt_BR" />
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pedido confirmado - Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<header class="topo"><div class="container topo-conteudo"><div><h1>Loja Web</h1><span>Programação para Web I</span></div>
<nav class="menu"><a href="${pageContext.request.contextPath}/">Início</a><a href="${pageContext.request.contextPath}/produtos">Produtos</a><a href="${pageContext.request.contextPath}/pedidos">Meus pedidos</a></nav></div></header>
<main class="container secao">
    <section class="card" style="max-width:720px;margin:30px auto;text-align:center">
        <div style="font-size:52px">✅</div>
        <h2>Pedido confirmado!</h2>
        <p>Seu pedido foi registrado com sucesso no PostgreSQL.</p>
        <p><strong>Número do pedido:</strong> #${pedido.id}</p>
        <p><strong>Data:</strong> <fmt:formatDate value="${pedido.dataHora}" pattern="dd/MM/yyyy HH:mm:ss"/></p>
        <p><strong>Total:</strong> <fmt:formatNumber value="${pedido.total}" type="currency" currencySymbol="R$"/></p>
        <p>O carrinho foi esvaziado após a confirmação.</p>
        <div class="hero-acoes" style="justify-content:center">
            <a class="btn btn-primario" href="${pageContext.request.contextPath}/produtos">Continuar comprando</a>
            <a class="btn btn-secundario" href="${pageContext.request.contextPath}/pedidos">Meus pedidos</a>
        </div>
    </section>
</main>
<footer><div class="container">Programação para Web I</div></footer>
</body></html>
