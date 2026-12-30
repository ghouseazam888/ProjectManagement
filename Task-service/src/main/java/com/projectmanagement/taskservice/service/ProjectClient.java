package com.projectmanagement.taskservice.service;

public interface ProjectClient {

    void checkViewAccess(Long projectId, Long userId);

    void checkEditAccess(Long projectId, Long userId);

}