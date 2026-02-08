package com.example.coplay.repository;

import com.example.coplay.models.Guild;
import com.example.coplay.models.GuildInvite;
import com.example.coplay.models.Message;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.ChildEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GuildRepository {
    private static GuildRepository instance;
    private final DatabaseReference guildsRef;
    private final DatabaseReference guildMessagesRef;
    private final DatabaseReference userGuildsRef;
    private final DatabaseReference guildInvitesRef;

    private GuildRepository() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        guildsRef = database.getReference("guilds");
        guildMessagesRef = database.getReference("guildMessages");
        userGuildsRef = database.getReference("userGuilds");
        guildInvitesRef = database.getReference("guildInvites");
    }

    public static synchronized GuildRepository getInstance() {
        if (instance == null) {
            instance = new GuildRepository();
        }
        return instance;
    }

    // Create a new guild
    public void createGuild(String name, String masterId, DataCallback<Guild> callback) {
        String guildId = guildsRef.push().getKey();
        if (guildId == null) {
            callback.onError("Failed to generate guild ID");
            return;
        }

        Guild guild = new Guild(guildId, name, masterId);

        guildsRef.child(guildId).setValue(guild)
            .addOnSuccessListener(aVoid -> {
                // Add guild to user's guild list
                userGuildsRef.child(masterId).child(guildId).setValue(true)
                    .addOnSuccessListener(v -> callback.onSuccess(guild))
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
            })
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // Get guild by ID
    public void getGuild(String guildId, DataCallback<Guild> callback) {
        guildsRef.child(guildId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                Guild guild = snapshot.getValue(Guild.class);
                if (guild != null) {
                    callback.onSuccess(guild);
                } else {
                    callback.onError("Guild not found");
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    // Get user's guilds
    public void getUserGuilds(String userId, DataCallback<List<Guild>> callback) {
        userGuildsRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<String> guildIds = new ArrayList<>();
                for (DataSnapshot guildSnapshot : snapshot.getChildren()) {
                    guildIds.add(guildSnapshot.getKey());
                }

                if (guildIds.isEmpty()) {
                    callback.onSuccess(new ArrayList<>());
                    return;
                }

                List<Guild> guilds = new ArrayList<>();
                final int[] loadedCount = {0};

                for (String guildId : guildIds) {
                    getGuild(guildId, new DataCallback<Guild>() {
                        @Override
                        public void onSuccess(Guild guild) {
                            guilds.add(guild);
                            loadedCount[0]++;
                            if (loadedCount[0] == guildIds.size()) {
                                callback.onSuccess(guilds);
                            }
                        }

                        @Override
                        public void onError(String error) {
                            loadedCount[0]++;
                            if (loadedCount[0] == guildIds.size()) {
                                callback.onSuccess(guilds);
                            }
                        }
                    });
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    // Rename guild (master only)
    public void renameGuild(String guildId, String actorId, String newName, DataCallback<Boolean> callback) {
        getGuild(guildId, new DataCallback<Guild>() {
            @Override
            public void onSuccess(Guild guild) {
                if (!guild.canRenameGuild(actorId)) {
                    callback.onError("Permission denied: Only Guild Master can rename the guild");
                    return;
                }

                guildsRef.child(guildId).child("name").setValue(newName)
                    .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    // Update announcement (master or manager)
    public void updateAnnouncement(String guildId, String actorId, String announcement, DataCallback<Boolean> callback) {
        getGuild(guildId, new DataCallback<Guild>() {
            @Override
            public void onSuccess(Guild guild) {
                if (!guild.canUpdateAnnouncement(actorId)) {
                    callback.onError("Permission denied: Only Guild Master or Managers can update announcements");
                    return;
                }

                guildsRef.child(guildId).child("announcement").setValue(announcement)
                    .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    // Send guild invite (master or manager) — creates a pending invite
    public void sendGuildInvite(String guildId, String guildName, String actorId,
                                String actorUsername, String targetUserId, DataCallback<Boolean> callback) {
        getGuild(guildId, new DataCallback<Guild>() {
            @Override
            public void onSuccess(Guild guild) {
                if (!guild.canInviteMembers(actorId)) {
                    callback.onError("Permission denied: Only Guild Master or Managers can invite members");
                    return;
                }

                if (guild.isFull()) {
                    callback.onError("Guild is full (max " + Guild.MAX_MEMBERS + " members)");
                    return;
                }

                if (guild.isMember(targetUserId)) {
                    callback.onError("User is already a member of this guild");
                    return;
                }

                // Check for existing pending invite
                hasPendingGuildInvite(guildId, targetUserId, new DataCallback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean hasPending) {
                        if (hasPending) {
                            callback.onError("An invite has already been sent to this user");
                            return;
                        }

                        String inviteId = guildInvitesRef.push().getKey();
                        if (inviteId == null) {
                            callback.onError("Failed to generate invite ID");
                            return;
                        }

                        GuildInvite invite = new GuildInvite(
                                inviteId, guildId, guildName,
                                actorId, actorUsername, targetUserId,
                                GuildInvite.STATUS_PENDING, System.currentTimeMillis()
                        );

                        Map<String, Object> inviteMap = new HashMap<>();
                        inviteMap.put("inviteId", invite.getInviteId());
                        inviteMap.put("guildId", invite.getGuildId());
                        inviteMap.put("guildName", invite.getGuildName());
                        inviteMap.put("fromUserId", invite.getFromUserId());
                        inviteMap.put("fromUsername", invite.getFromUsername());
                        inviteMap.put("toUserId", invite.getToUserId());
                        inviteMap.put("status", invite.getStatus());
                        inviteMap.put("timestamp", invite.getTimestamp());

                        guildInvitesRef.child(inviteId).setValue(inviteMap)
                                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                                .addOnFailureListener(e -> callback.onError(e.getMessage()));
                    }

                    @Override
                    public void onError(String error) {
                        callback.onError(error);
                    }
                });
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    // Accept a guild invite — adds user to guild
    public void acceptGuildInvite(String inviteId, String guildId, String userId, DataCallback<Boolean> callback) {
        guildInvitesRef.child(inviteId).child("status").setValue(GuildInvite.STATUS_ACCEPTED)
                .addOnSuccessListener(aVoid -> {
                    // Add member to guild
                    guildsRef.child(guildId).child("members").child(userId).setValue(Guild.ROLE_MEMBER)
                            .addOnSuccessListener(v -> {
                                // Add guild to user's guild list
                                userGuildsRef.child(userId).child(guildId).setValue(true)
                                        .addOnSuccessListener(v2 -> callback.onSuccess(true))
                                        .addOnFailureListener(e -> callback.onError(e.getMessage()));
                            })
                            .addOnFailureListener(e -> callback.onError(e.getMessage()));
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // Decline a guild invite
    public void declineGuildInvite(String inviteId, DataCallback<Boolean> callback) {
        guildInvitesRef.child(inviteId).child("status").setValue(GuildInvite.STATUS_DECLINED)
                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // Get pending guild invites for a user
    public void getPendingGuildInvites(String userId, DataCallback<List<GuildInvite>> callback) {
        guildInvitesRef.orderByChild("toUserId").equalTo(userId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        List<GuildInvite> invites = new ArrayList<>();
                        for (DataSnapshot inviteSnapshot : snapshot.getChildren()) {
                            GuildInvite invite = inviteSnapshot.getValue(GuildInvite.class);
                            if (invite != null && GuildInvite.STATUS_PENDING.equals(invite.getStatus())) {
                                invites.add(invite);
                            }
                        }
                        callback.onSuccess(invites);
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        callback.onError(error.getMessage());
                    }
                });
    }

    // Check if a pending invite already exists for a guild + user
    public void hasPendingGuildInvite(String guildId, String targetUserId, DataCallback<Boolean> callback) {
        guildInvitesRef.orderByChild("toUserId").equalTo(targetUserId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        for (DataSnapshot inviteSnapshot : snapshot.getChildren()) {
                            GuildInvite invite = inviteSnapshot.getValue(GuildInvite.class);
                            if (invite != null &&
                                    guildId.equals(invite.getGuildId()) &&
                                    GuildInvite.STATUS_PENDING.equals(invite.getStatus())) {
                                callback.onSuccess(true);
                                return;
                            }
                        }
                        callback.onSuccess(false);
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        callback.onError(error.getMessage());
                    }
                });
    }

    // Remove member
    public void removeMember(String guildId, String actorId, String targetId, DataCallback<Boolean> callback) {
        getGuild(guildId, new DataCallback<Guild>() {
            @Override
            public void onSuccess(Guild guild) {
                if (!guild.canRemoveMember(actorId, targetId)) {
                    callback.onError("Permission denied: Cannot remove this member");
                    return;
                }

                // Remove member from guild
                guildsRef.child(guildId).child("members").child(targetId).removeValue()
                    .addOnSuccessListener(aVoid -> {
                        // Remove guild from user's guild list
                        userGuildsRef.child(targetId).child(guildId).removeValue()
                            .addOnSuccessListener(v -> callback.onSuccess(true))
                            .addOnFailureListener(e -> callback.onError(e.getMessage()));
                    })
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    // Leave guild (any member except master)
    public void leaveGuild(String guildId, String userId, DataCallback<Boolean> callback) {
        getGuild(guildId, new DataCallback<Guild>() {
            @Override
            public void onSuccess(Guild guild) {
                if (Guild.ROLE_MASTER.equals(guild.getMemberRole(userId))) {
                    callback.onError("Guild Master cannot leave. Transfer ownership or disband the guild.");
                    return;
                }

                // Remove member from guild
                guildsRef.child(guildId).child("members").child(userId).removeValue()
                    .addOnSuccessListener(aVoid -> {
                        // Remove guild from user's guild list
                        userGuildsRef.child(userId).child(guildId).removeValue()
                            .addOnSuccessListener(v -> callback.onSuccess(true))
                            .addOnFailureListener(e -> callback.onError(e.getMessage()));
                    })
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    // Promote to manager (master only)
    public void promoteToManager(String guildId, String actorId, String targetId, DataCallback<Boolean> callback) {
        getGuild(guildId, new DataCallback<Guild>() {
            @Override
            public void onSuccess(Guild guild) {
                if (!guild.canPromoteToManager(actorId, targetId)) {
                    callback.onError("Permission denied: Cannot promote this member");
                    return;
                }

                guildsRef.child(guildId).child("members").child(targetId).setValue(Guild.ROLE_MANAGER)
                    .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    // Demote manager to member (master only)
    public void demoteToMember(String guildId, String actorId, String targetId, DataCallback<Boolean> callback) {
        getGuild(guildId, new DataCallback<Guild>() {
            @Override
            public void onSuccess(Guild guild) {
                if (!guild.canDemoteManager(actorId, targetId)) {
                    callback.onError("Permission denied: Cannot demote this member");
                    return;
                }

                guildsRef.child(guildId).child("members").child(targetId).setValue(Guild.ROLE_MEMBER)
                    .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    // Send guild message
    public void sendGuildMessage(String guildId, String senderId, String senderUsername, String text, DataCallback<Boolean> callback) {
        String messageId = guildMessagesRef.child(guildId).push().getKey();
        if (messageId == null) {
            callback.onError("Failed to generate message ID");
            return;
        }

        Message message = new Message(messageId, senderId, senderUsername, text, System.currentTimeMillis(), guildId);

        Map<String, Object> messageMap = new HashMap<>();
        messageMap.put("messageId", message.getMessageId());
        messageMap.put("senderId", message.getSenderId());
        messageMap.put("senderUsername", message.getSenderUsername());
        messageMap.put("text", message.getText());
        messageMap.put("timestamp", message.getTimestamp());
        messageMap.put("chatId", message.getChatId());

        guildMessagesRef.child(guildId).child(messageId).setValue(messageMap)
            .addOnSuccessListener(aVoid -> callback.onSuccess(true))
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // Get guild messages
    public void getGuildMessages(String guildId, int limit, DataCallback<List<Message>> callback) {
        guildMessagesRef.child(guildId).orderByChild("timestamp").limitToLast(limit)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    List<Message> messages = new ArrayList<>();
                    for (DataSnapshot messageSnapshot : snapshot.getChildren()) {
                        Message message = messageSnapshot.getValue(Message.class);
                        if (message != null) {
                            messages.add(message);
                        }
                    }
                    callback.onSuccess(messages);
                }

                @Override
                public void onCancelled(DatabaseError error) {
                    callback.onError(error.getMessage());
                }
            });
    }

    // Listen to guild messages
    public void listenToGuildMessages(String guildId, ChildEventListener listener) {
        guildMessagesRef.child(guildId).orderByChild("timestamp").addChildEventListener(listener);
    }

    public void removeGuildMessagesListener(String guildId, ChildEventListener listener) {
        guildMessagesRef.child(guildId).removeEventListener(listener);
    }

    // Listen to guild changes
    public void listenToGuild(String guildId, ValueEventListener listener) {
        guildsRef.child(guildId).addValueEventListener(listener);
    }

    public void removeGuildListener(String guildId, ValueEventListener listener) {
        guildsRef.child(guildId).removeEventListener(listener);
    }

    public interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String error);
    }
}
