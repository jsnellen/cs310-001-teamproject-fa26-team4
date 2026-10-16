package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.ShiftAssignment;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ShiftAssignmentDAO {
    
    private final DAOFactory daoFactory;
    
    ShiftAssignmentDAO(DAOFactory daoFactory){
        
        this.daoFactory = daoFactory;
        
    }
    
    public ShiftAssignment create(int employeeId, int shiftId, LocalDate workDate){
        
        String sql = "iNSERT INTO shift_assignment " + "(employeeid, shiftid, workdate) VALUES (?, ?, ?)";
        
        try{
            
            Connection conn = daoFactory.getConnection();
            
            try(PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
                
                ps.setInt(1, employeeId);
                ps.setInt(2, shiftId);
                ps.setDate(3, Date.valueOf(workDate));
                ps.executeUpdate();
                
                try(ResultSet keys = ps.getGeneratedKeys()){
                    
                    if(keys.next()){
                        
                        return new ShiftAssignment(keys.getInt(1), employeeId, shiftId, workDate);
                        
                    }
                }
            }
            
        } catch(SQLException e){
            
            throw new DAOException(e.getMessage());
        }
        
        throw new DAOException("COuld not create shift assignment.");
    }
    
    public List<ShiftAssignment> list(LocalDate workDate){
        
        List<ShiftAssignment> assignments = new ArrayList<>();
        
        String sql = "SELECT id, employeeid, shiftid, workdate " + "FROM shift_assignment WHERE workdate = ? " + "ORDER BY employeeid";
        
        try{
            
            Connection conn = daoFactory.getConnection();
            
            try(PreparedStatement ps = conn.prepareStatement(sql)){
                
                ps.setDate(1, Date.valueOf(workDate));
                
                try(ResultSet rs = ps.executeQuery()){
                    
                    while(rs.next()){
                        
                        assignments.add(new ShiftAssignment(rs.getInt("id"), rs.getInt("employeeid"), rs.getInt("shiftid"), rs.getDate("workdate").toLocalDate()));
                    }
                }
            }
            
        }catch(SQLException e){
            
            throw new DAOException(e.getMessage());
            
        }
        
        return assignments;
        
    }
    
}
