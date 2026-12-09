package com.ecole.ScolarWeb.controller;

import com.ecole.ScolarWeb.util.DAOFactory;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        var dao = DAOFactory.getDashboardDAO();
        request.setAttribute("etudiantsParFiliere", dao.compterEtudiantsParFiliere());
        request.setAttribute("tauxParModule", dao.tauxReussiteParModule());
        request.setAttribute("topEtudiants", dao.topCinqMoyennes());
        request.getRequestDispatcher("/WEB-INF/views/dashboard/index.jsp").forward(request, response);
    }
}
