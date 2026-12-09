package com.ecole.ScolarWeb.dao;

import com.ecole.ScolarWeb.model.DashboardFiliereStat;
import com.ecole.ScolarWeb.model.DashboardModuleStat;
import com.ecole.ScolarWeb.model.DashboardTopEtudiant;
import java.util.List;

public interface DashboardDAO {
    List<DashboardFiliereStat> compterEtudiantsParFiliere();
    List<DashboardModuleStat> tauxReussiteParModule();
    List<DashboardTopEtudiant> topCinqMoyennes();
}
