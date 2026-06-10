package com.example.mimo_coffee.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.example.mimo_coffee.entitis.User;

public interface UserRepository extends JpaRepository<User, Integer> {
    @Query("Select u from User u where u.email = :email")
    Optional<User> findByEmail(@Param("email") String email);

    @Modifying
    @Transactional
    @Query(value = "Insert into User (userName, email, password, roleId, address, phone) values (:userName, :email, :password, :roleId, :address, :phone)")
    int saveUser(@Param("userName") String userName, @Param("email") String email, @Param("password") String password,
            @Param("roleId") Integer roleId, @Param("address") String address, @Param("phone") String phone);

    @Modifying
    @Transactional
    @Query(value = "Update User u Set u.userName =:userName, u.address =:address, u.phone =:phone, u.updatedAt =:updatedAt where u.id =:id")
    int updateProfile(@Param("id") Integer id, @Param("userName") String userName, @Param("address") String address,
            @Param("phone") String phone, @Param("updatedAt") LocalDateTime updatedAt);

    @Query(value = "Select u from User u where u.id =:id ")
    Optional<User> findById(@Param("id") Integer id);

    @Modifying
    @Transactional
    @Query(value = "Update User u Set u.password =:password where u.id =:id")
    void updatePass(@Param("id") Integer id, @Param("password") String password);

    @Modifying
    @Transactional
    @Query(value = "Update User u set u.roleId =:roleId where u.id =:id")
    void updateRoleId(@Param("id") Integer id, @Param("roleId") Integer roleId);
}
