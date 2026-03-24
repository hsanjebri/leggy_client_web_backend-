package user.domain.repository;



import user.domain.model.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;


public interface UserRepository {

    Optional<UserEntity> findByEmail(String email);

    UserEntity saveUser(UserEntity user);

    ClientEntity saveClient(ClientEntity client);

    Optional<UserEntity> findById(String userId);

    Optional<ClientEntity> findClientById(String userId);
    LivreurEntity saveLivreur(LivreurEntity livreur);

    RestaurantManagerEntity saveRestaurantManager(RestaurantManagerEntity manager);

    ModerateurEntity saveModerateur(ModerateurEntity moderateur);
    FinancierEntity saveFinancier(FinancierEntity financier);


    boolean existsByUsername(String username);
    List<LivreurEntity> findAvailableLivreurs();

    boolean existsByPhoneNumber(String phoneNumber);

    Optional<UserEntity> findByUsername(String username);
    List<ClientEntity> findByIdIn(List<String> ids);


    List<UserEntity> findAllNonModerateurUsers();
     Map<String, Long> countConnectedUsersByRole();
     long countActiveUsers() ;
     void deleteById(String id);
     void updateStatus(String userId, Status status);


    boolean existsById(String clientId);

    List<LivreurEntity> findByIsAssignedFalse();

}

 




