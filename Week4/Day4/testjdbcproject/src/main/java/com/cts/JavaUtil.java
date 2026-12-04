package com.cts;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (database layer) for the Users table.
 *
 * Demonstrates using BOTH classes:
 *   - User    (entity)  : mirrors the Users table. Used ONLY inside this class
 *                         when talking to the database (ResultSet <-> User).
 *   - UserDTO (DTO)     : what this class accepts from / returns to callers
 *                         such as TestJDBC. Callers never see User.
 *
 * Flow:
 *   READ  : DB -> ResultSet -> User (mapRow) -> UserDTO (toDTO)    -> caller
 *   WRITE : caller -> UserDTO -> User (toEntity) -> PreparedStatement -> DB
 */
public class JavaUtil {
    public Connection getConnection() {
        String dbURL = "jdbc:mysql://localhost:3306/wipro?useSSL=false";
        String dbUser = "devuser";
        String dbPassword = "qjk2epd2gua-tfk6XBF";

        try {
            Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPassword);

            if (conn != null) {
                return conn;
            } else {
                System.out.println("Incorrect credentials");
            return null;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public List<UserDTO> getAllUsers() {
        String sql = "SELECT id, firstName, lastName, email FROM users";
        List<UserDTO> users = new ArrayList<>();
        try (Connection conn = getConnection(); Statement statement = conn.createStatement()) {
            ResultSet result = statement.executeQuery(sql);
            while (result.next()) {
                User user = mapRow(result);
                UserDTO userDTO = toDTO(user);
                users.add(userDTO);
            }
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return users;
    }

    public UserDTO getUserById(long id) {
        String sql = "SELECT id, email, firstname, lastname FROM users WHERE id = ?";
        try (
            Connection conn = getConnection();
            PreparedStatement statement = conn.prepareStatement(sql);
        ) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return toDTO(mapRow(result));
                }
            }
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return null;
    }

    public void updateRecord(UserDTO udto) {
        String sql = "UPDATE users SET firstname = ?, lastname = ?, email = ? WHERE id = ?";
        try (
            Connection conn = getConnection();
            PreparedStatement statement = conn.prepareStatement(sql);
        ) {
            statement.setString(1, udto.getFirstname());
            statement.setString(2, udto.getLastname());
            statement.setString(3, udto.getEmail());
            statement.setLong(4, udto.getId());
            statement.execute();
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public void deleteRecord(UserDTO dto) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (
            Connection conn = getConnection();
            PreparedStatement statement = conn.prepareStatement(sql);
        ) {
            statement.setLong(1, dto.getId());
            statement.execute();
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public void insertUser(UserDTO dto) {
        String sql = "INSERT INTO users VALUES (?, ?, ?, ?)";
        try (
            Connection conn = getConnection();
            PreparedStatement statement = conn.prepareStatement(sql);
        ) {
            statement.setLong(1, dto.getId());
            statement.setString(2, dto.getFirstname());
            statement.setString(3, dto.getLastname());
            statement.setString(4, dto.getEmail());
            statement.execute();
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public int addNumber(int num1, int num2) {
        String sql = "{? = call add_numbers(?, ?)}";
        try (
            Connection conn = getConnection();
            CallableStatement stmt = conn.prepareCall(sql);
        ) {
            stmt.registerOutParameter(1, Types.INTEGER);
            stmt.setInt(2, num1);
            stmt.setInt(3, num2);
            stmt.execute();

            int result = stmt.getInt(1);
            return result;
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return 0;
    }

    public void printMetaData() {
        String sql = "SELECT id, email, firstname, lastname FROM users WHERE id = 1";

        try (
            Connection conn = getConnection();
            PreparedStatement statement = conn.prepareStatement(sql);
        ) {
            try (ResultSet result = statement.executeQuery();) {
                ResultSetMetaData meta = result.getMetaData();
                int n = meta.getColumnCount();
                for(int i = 1; i <= n; i++) {
                    System.out.println("Column label: " + meta.getColumnLabel(i));
                    System.out.println("Column Name: " + meta.getColumnName(i));
                    System.out.println("Column Type: " + meta.getColumnTypeName(i));
                }
            }
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

    // Converts the current ResultSet row into a User ENTITY (DB row -> entity)
	private User mapRow(ResultSet result) throws SQLException {
		User user = new User();
		user.setId(result.getLong("id"));
		user.setEmail(result.getString("email"));
		user.setFirstname(result.getString("firstname"));
		user.setLastname(result.getString("lastname"));
		return user;
	}

	// Entity -> DTO : used when sending data OUT of the DAO to callers
	private UserDTO toDTO(User user) {
		if (user == null) return null;
		return new UserDTO(user.getId(), user.getFirstname(), user.getLastname(), user.getEmail());
	}

	// DTO -> Entity : used when data comes IN from callers to be saved
	private User toEntity(UserDTO dto) {
		if (dto == null) return null;
		return new User(dto.getId(), dto.getFirstname(), dto.getLastname(), dto.getEmail());
	}
}

