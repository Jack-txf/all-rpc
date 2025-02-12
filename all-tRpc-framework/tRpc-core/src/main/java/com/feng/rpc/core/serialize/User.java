package com.feng.rpc.core.serialize;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

@Setter
@Getter
public class User implements Serializable { // 要能够序列化！！！！！！！！
    @Serial
    private static final long serialVersionUID = 1L;

    private String name;
    private int age;
    private String sex;
    private List<String> hobby;

    @Override
    public String toString() {
        return "User{" +
                "name='" + name + '\'' +
                ", age=" + age +
                ", sex='" + sex + '\'' +
                ", hobby=" + hobby +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return age == user.age && Objects.equals(name, user.name) && Objects.equals(sex, user.sex) && Objects.equals(hobby, user.hobby);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, age, sex, hobby);
    }

    public User() {
    }

    public User(String name, int age, String sex, List<String> hobby) {
        this.name = name;
        this.age = age;
        this.sex = sex;
        this.hobby = hobby;
    }

}
