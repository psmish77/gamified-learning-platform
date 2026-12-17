package com.piyushmishra.gamified.model;
import jakarta.persistence.*; import java.time.Instant; import java.util.*;
public class Learning {
 @Entity @Table(name="learning_modules") public static class Module {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @Column(nullable=false) public String title; public String description; public String category;
  protected Module(){} public Module(String t,String d,String c){title=t;description=d;category=c;} }
 @Entity public static class Quiz {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @Column(nullable=false) public String title; @ManyToOne(optional=false) public Module module;
  @OneToMany(cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.EAGER) public List<Question> questions=new ArrayList<>();
  protected Quiz(){} public Quiz(String t,Module m){title=t;module=m;} }
 @Entity public static class Question {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @Column(nullable=false,length=1000) public String text;
  @ElementCollection(fetch=FetchType.EAGER) public List<String> options=new ArrayList<>();
  public int correctIndex; public int points;
  protected Question(){} public Question(String t,List<String> o,int c,int p){text=t;options=o;correctIndex=c;points=p;} }
 @Entity public static class Attempt {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @ManyToOne(optional=false) public AppUser learner; @ManyToOne(optional=false) public Quiz quiz;
  public int score; public int maxScore; public Instant submittedAt=Instant.now();
  protected Attempt(){} public Attempt(AppUser l,Quiz q,int s,int m){learner=l;quiz=q;score=s;maxScore=m;} }
 @Entity public static class Badge {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @Column(nullable=false,unique=true) public String name; public String description; public int pointsRequired;
  protected Badge(){} public Badge(String n,String d,int p){name=n;description=d;pointsRequired=p;} }
 @Entity @Table(uniqueConstraints=@UniqueConstraint(columnNames={"learner_id","badge_id"})) public static class UserBadge {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @ManyToOne(optional=false) public AppUser learner; @ManyToOne(optional=false) public Badge badge; public Instant awardedAt=Instant.now();
  protected UserBadge(){} public UserBadge(AppUser l,Badge b){learner=l;badge=b;} }
}
