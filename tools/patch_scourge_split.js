// 荒漠灾虫机制补完（对照灾厄 wiki）：
// 1) 节数 17/20/23 -> 15/18/21（加上头 = 16/19/22）
// 2) 狂暴倍率 1.45 -> 3.6667（wiki：+266.67% 速度）
// 3) 距离玩家超过 125 格强制掉头
// 4) 血量 <= 50% 钻地分裂：本体无敌 + 隐身，召唤 2 只沙漠祸害；全灭后本体归位
// 5) 沙漠祸害模式：5 节、低血、禁用钻地齐射与分裂（同一实体类型，靠 nuisance 标记）
const fs = require('fs');

const FILE = 'src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java';
let s = fs.readFileSync(FILE, 'utf8');
let miss = 0;

function rep(from, to, tag) {
  if (!s.includes(from)) { console.log('MISS  ' + tag); miss++; return; }
  s = s.split(from).join(to);
  console.log('OK    ' + tag);
}

// ---- 1) 构造允许子类 ----
rep('public DesertScourgeEntity(EntityType<DesertScourgeEntity> type, Level world) {',
    'public DesertScourgeEntity(EntityType<? extends DesertScourgeEntity> type, Level world) {', 'ctor 泛型放宽');

// ---- 2) 节数 ----
rep(`		return switch (this.level().getDifficulty()) {
			case PEACEFUL, EASY -> 17;
			case NORMAL -> 20;
			case HARD -> 23;
		};`,
`		if (this.isNuisance()) return 5;
		return switch (this.level().getDifficulty()) {
			case PEACEFUL, EASY -> 15;
			case NORMAL -> 18;
			case HARD -> 21;
		};`, '节数 15/18/21 + 祸害 5');

// ---- 3) 狂暴倍率 ----
rep('private static final double ENRAGE_SPEED_SCALE = 1.45;',
    'private static final double ENRAGE_SPEED_SCALE = 3.6667;', '狂暴速度 +266.67%');

// ---- 4) 新字段 ----
rep(`	/** 钻地齐射冷却，计数到 0 才能再次钻地 */
	private int burrowCooldown = BURROW_COOLDOWN_TICKS;`,
`	/** 钻地齐射冷却，计数到 0 才能再次钻地 */
	private int burrowCooldown = BURROW_COOLDOWN_TICKS;

	/** 是否已经进入过「分裂」阶段（只触发一次） */
	private boolean splitDone = false;
	/** 分裂阶段进行中：本体隐身无敌，等两只沙漠祸害死光 */
	private boolean splitActive = false;
	/** 本体在分裂阶段前的位置，归位时用 */
	private net.minecraft.world.phys.Vec3 splitReturnPos = null;
	/** 分裂出来的沙漠祸害 */
	private final List<DesertScourgeEntity> nuisances = new java.util.concurrent.CopyOnWriteArrayList<>();
	/** 自己是不是沙漠祸害（本体 false）。祸害不再分裂、不钻地齐射、节数固定 5 */
	private boolean nuisance = false;`, '分裂/祸害字段');

// ---- 5) 祸害访问器 + 分裂逻辑（插在 apexVolleyCount 前面） ----
rep(`	/** 顶点齐射的发数：经典 12，困难 18，多人每多一人 +3，上限 24 */`,
`	public boolean isNuisance() {
		return this.nuisance;
	}

	/** 标记为沙漠祸害：节数、血量、伤害、行为全部降级（wiki：本体 50% 血时召出的小型同族） */
	public void setNuisance(boolean value) {
		this.nuisance = value;
		if (value) {
			this.bossInfo.setVisible(false);
			this.splitDone = true;
			if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
				float hp = (float) (507.0D * (this.level().getDifficulty() == Difficulty.HARD ? 1.4D : 1.0D));
				this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(hp);
				this.setHealth(hp);
			}
			if (this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
				this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(4.6D);
			}
			if (this.getAttribute(Attributes.ARMOR) != null) {
				this.getAttribute(Attributes.ARMOR).setBaseValue(1.0D);
			}
		}
	}

	/** 分裂阶段是否还在进行（本体处于「不存在」状态） */
	public boolean isSplitActive() {
		return this.splitActive;
	}

	/**
	 * wiki：血量掉到 50%（普通）/ 75%（困难）后，本体钻地、免疫伤害，召出两只沙漠祸害；
	 * 祸害全部死亡前本体不出现。
	 */
	private void tickSplitPhase(LivingEntity target) {
		if (this.splitDone || this.nuisance) return;
		float ratio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
		float threshold = this.level().getDifficulty() == Difficulty.HARD ? 0.75F : 0.50F;
		if (!this.splitActive && ratio <= threshold) {
			this.beginSplit(target);
			return;
		}
		if (!this.splitActive) return;

		// 清掉已经死掉的
		this.nuisances.removeIf(n -> n == null || !n.isAlive() || n.isRemoved());
		if (!this.nuisances.isEmpty()) {
			// 本体不存在：不移动、不结算伤害，就地保持隐身
			return;
		}
		// 两只都死了：本体归位
		this.splitActive = false;
		this.splitDone = true;
		this.setInvulnerable(false);
		this.setInvisible(false);
		this.bossInfo.setVisible(true);
		Vec3 back = this.splitReturnPos != null ? this.splitReturnPos : target.position().add(0, 12, 0);
		this.setPos(back.x, Math.max(back.y, target.getY() + 8.0), back.z);
		this.setState(1);
		this.firstAttack = false;
		this.playSound(net.build.crossbound.init.CrossboundModSounds.SCOURGE_ROAR.get(), 3.0F, 0.9F);
		if (target instanceof Player p) {
			p.displayClientMessage(net.minecraft.network.chat.Component.literal("荒漠灾虫重新钻出地面！"), true);
		}
	}

	private void beginSplit(LivingEntity target) {
		this.splitActive = true;
		this.splitReturnPos = this.position();
		this.setInvulnerable(true);
		this.setInvisible(true);
		this.bossInfo.setVisible(false);
		this.setState(1);
		// 本体缩到很深的岩层里，靠 isInvisible 让整条链一起隐身
		this.setPos(this.getX(), Math.max(this.level().getMinBuildHeight() + 3, target.getY() - 40.0), this.getZ());

		this.playSound(net.build.crossbound.init.CrossboundModSounds.SCOURGE_ROAR.get(), 3.0F, 0.8F);
		for (Player p : this.findPlayers(96.0)) {
			p.displayClientMessage(net.minecraft.network.chat.Component.literal("荒漠灾虫钻入地下，唤出了沙漠祸害！"), true);
		}

		for (int i = 0; i < 2; i++) {
			DesertScourgeEntity baby = new DesertScourgeEntity(CrossboundModEntities.DESERT_SCOURGE.get(), this.level());
			double angle = Math.PI * i + this.random.nextDouble() * 0.6;
			double x = target.getX() + Math.cos(angle) * 9.0;
			double z = target.getZ() + Math.sin(angle) * 9.0;
			baby.moveTo(x, target.getY() - 3.0, z, this.random.nextFloat() * 360.0F, 0.0F);
			baby.setNuisance(true);
			baby.setTarget(target);
			if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
				baby.finalizeSpawn(serverLevel, this.level().getCurrentDifficultyAt(baby.blockPosition()),
						net.minecraft.world.entity.MobSpawnType.MOB_SUMMONED, null, null);
			}
			baby.setNuisance(true);
			baby.setTarget(target);
			this.level().addFreshEntity(baby);
			this.nuisances.add(baby);
		}
	}

	/** 顶点齐射的发数：经典 12，困难 18，多人每多一人 +3，上限 24 */`, '分裂阶段实现');

// ---- 6) tick 里挂上分裂与 125 格规则 ----
rep(`		if (!this.enraged && this.outsideDesertTicks >= 100) this.enterEnrage();`,
`		if (!this.enraged && this.outsideDesertTicks >= 100) this.enterEnrage();

		// wiki：离玩家超过 125 格会被强制掉头回来
		if (this.distanceTo(target) > 125.0F) {
			this.setState(0);
			this.lookAtPos(target.position(), 180.0F, 180.0F);
		}

		// wiki：50% 血分裂
		this.tickSplitPhase(target);
		if (this.splitActive) {
			// 本体「不存在」：只维护链路位置，不推进任何攻击状态
			this.updateSegmentChain();
			return;
		}`, 'tick 挂分裂 + 125 格');

// ---- 7) 祸害禁用钻地齐射 + 祸害的分裂不再触发 ----
rep(`				if (this.burrowCooldown <= 0 && healthRatio <= 0.5F) {`,
    `				if (this.burrowCooldown <= 0 && healthRatio <= 0.5F && !this.nuisance) {`, '祸害禁钻地齐射');

// ---- 8) setNuisance 前先建好实体再标（finalizeSpawn 会重置血量），所以此处保底再调一次已写在上面 ----

fs.writeFileSync(FILE, s);
console.log(miss === 0 ? 'ALL PATCHED' : (miss + ' MISSES'));
