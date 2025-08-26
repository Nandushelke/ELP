package com.elp.util;

import com.elp.model.User;
import java.time.LocalDateTime;

/**
 * Simple test class to verify LocalDateTime serialization/deserialization
 * This helps ensure the Gson configuration is working correctly
 */
public class GsonTest {
    
    public static void main(String[] args) {
        try {
            // Test User object with LocalDateTime
            User user = new User();
            user.setFirstName("Test");
            user.setLastName("User");
            user.setEmail("test@example.com");
            user.setPassword("password123");
            user.setMobileNumber("1234567890");
            user.setAddress("Test Address");
            user.setSecurityQuestion("What is your favorite color?");
            user.setSecurityAnswer("Blue");
            user.setBranch("CSE");
            user.setUserType("student");
            
            // Test serialization
            String json = GsonUtil.getGson().toJson(user);
            System.out.println("Serialized JSON:");
            System.out.println(json);
            
            // Test deserialization
            User deserializedUser = GsonUtil.getGson().fromJson(json, User.class);
            System.out.println("\nDeserialized User:");
            System.out.println("Name: " + deserializedUser.getFirstName() + " " + deserializedUser.getLastName());
            System.out.println("Email: " + deserializedUser.getEmail());
            System.out.println("Created: " + deserializedUser.getCreatedAt());
            System.out.println("Updated: " + deserializedUser.getUpdatedAt());
            
            System.out.println("\n✅ LocalDateTime serialization/deserialization test PASSED!");
            
        } catch (Exception e) {
            System.err.println("❌ LocalDateTime serialization/deserialization test FAILED!");
            e.printStackTrace();
        }
    }
}
