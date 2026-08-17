package com.jarurat.mailer.repositories;

import com.jarurat.mailer.models.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

public interface ContactRepository extends JpaRepository<Contact, Long> {
    List<Contact> findByCampaignNameAndStatus(String campaignName, String status);
    List<Contact> findByEmail(String email);
    Optional<Contact> findByUnsubscribeToken(String unsubscribeToken);
    boolean existsByCampaignNameAndEmail(String campaignName, String email);
    
    // EXCLUDES Unsubscribed contacts from both CSV lists!
    List<Contact> findByCampaignNameAndClickedUrlIsNotNullAndStatusNot(String campaignName, String status);
    List<Contact> findByCampaignNameAndClickedUrlIsNullAndStatusNot(String campaignName, String status);
    
    @Transactional
    @Modifying
    void deleteByCampaignName(String campaignName);
    
    long countByCampaignNameAndStatus(String campaignName, String status);

    // Sent / clicked / unsubscribed for every campaign in one grouped query, so the
    // overview page does not run a separate count per campaign. Clicked excludes
    // unsubscribed contacts to match the CSV export logic above.
    @Query("""
            SELECT c.campaignName AS campaignName,
                   SUM(CASE WHEN c.status = 'SENT' THEN 1L ELSE 0L END) AS sent,
                   SUM(CASE WHEN c.clickedUrl IS NOT NULL AND c.status <> 'UNSUBSCRIBED' THEN 1L ELSE 0L END) AS clicked,
                   SUM(CASE WHEN c.status = 'UNSUBSCRIBED' THEN 1L ELSE 0L END) AS unsubscribed
            FROM Contact c
            GROUP BY c.campaignName
            """)
    List<CampaignCounts> countPerCampaign();

    interface CampaignCounts {
        String getCampaignName();
        long getSent();
        long getClicked();
        long getUnsubscribed();
    }
}