package com.example.jobnextu.DB;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.example.jobnextu.Model.Job;
import java.util.List;

@Dao
public interface JobDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(Job job);

    @Update
    void update(Job job);

    @Delete
    void delete(Job job);

    @Query("SELECT * FROM jobs_table ORDER BY id DESC")
    List<Job> getAllJobs();

    @Query("SELECT * FROM jobs_table WHERE id = :id LIMIT 1")
    Job findById(int id);

    @Query("SELECT * FROM jobs_table WHERE id IN (SELECT job_id FROM applications_table WHERE applicant_username = :username) ORDER BY id DESC")
    List<Job> getAppliedJobsForUser(String username);

    @Query("SELECT * FROM jobs_table WHERE author_username = :username ORDER BY id DESC")
    List<Job> getPostedJobsForUser(String username);

    @Query("SELECT * FROM jobs_table WHERE job_title LIKE :query ORDER BY id DESC")
    List<Job> searchJobsByTitle(String query);
}